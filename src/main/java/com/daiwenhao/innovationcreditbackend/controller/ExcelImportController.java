package com.daiwenhao.innovationcreditbackend.controller;

import com.daiwenhao.innovationcreditbackend.entity.User;
import com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO;
import com.daiwenhao.innovationcreditbackend.service.ExcelImportService;
import com.daiwenhao.innovationcreditbackend.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Excel导入控制器
 * 负责处理Excel文件上传和导入相关的HTTP请求
 */
@RestController
@RequestMapping("/excel")
public class ExcelImportController {

    @Resource
    private ExcelImportService excelImportService;

    @Resource
    private UserService userService;

    /**
     * 导入Excel文件数据
     * @param file Excel文件
     * @param importType 导入类型（student: 学生信息, participant: 活动参与者）
     * @param activityId 活动ID（仅当导入类型为participant时需要）
     * @return 响应结果
     */
    @PostMapping("/import")
    public ResponseVO importExcel(@RequestParam("file") MultipartFile file, 
                                  @RequestParam("importType") String importType, 
                                  @RequestParam(value = "activityId", required = false) Long activityId) {
        try {
            // 获取当前用户信息
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = null;
            
            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof User) {
                    currentUser = (User) principal;
                } else if (principal instanceof String) {
                    // 如果principal是用户名，从数据库查询
                    currentUser = userService.getByUsername((String) principal);
                }
            }
            
            if (currentUser == null) {
                return ResponseVO.error("未授权访问，请先登录");
            }
            
            // 验证Excel文件
            if (!excelImportService.validateExcel(file)) {
                return ResponseVO.error("无效的Excel文件，请上传.xlsx格式的文件");
            }

            // 构建参数
            Map<String, Object> params = new HashMap<>();
            if ("participant".equals(importType) && activityId != null) {
                params.put("activityId", activityId);
            }
            
            // 传递当前用户信息用于权限检查
            params.put("currentUser", currentUser);

            // 调用导入服务
            Map<String, Object> result = excelImportService.importExcel(file, importType, params);

            return ResponseVO.success(result);
        } catch (Exception e) {
            return ResponseVO.error("导入失败: " + e.getMessage());
        }
    }

    /**
     * 验证Excel文件
     * @param file Excel文件
     * @return 响应结果
     */
    @PostMapping("/validate")
    public ResponseVO validateExcel(@RequestParam("file") MultipartFile file) {
        try {
            boolean valid = excelImportService.validateExcel(file);
            if (valid) {
                return ResponseVO.success("Excel文件验证通过");
            } else {
                return ResponseVO.error("无效的Excel文件，请上传.xlsx格式的文件");
            }
        } catch (Exception e) {
            return ResponseVO.error("验证失败: " + e.getMessage());
        }
    }

    @PostMapping("/parse")
    public ResponseVO parseExcel(@RequestParam("file") MultipartFile file) {
        try {
            // 获取当前用户信息
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = null;
            
            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof User) {
                    currentUser = (User) principal;
                } else if (principal instanceof String) {
                    // 如果principal是用户名，从数据库查询
                    currentUser = userService.getByUsername((String) principal);
                }
            }
            
            if (currentUser == null) {
                return ResponseVO.error("未授权访问，请先登录");
            }
            
            if (!excelImportService.validateExcel(file)) {
                return ResponseVO.error("无效的Excel文件，请上传.xlsx格式的文件");
            }
            
            List<Map<String, Object>> previewData = excelImportService.parseExcelPreview(file);
            return ResponseVO.success(previewData);
        } catch (Exception e) {
            return ResponseVO.error("解析Excel文件失败: " + e.getMessage());
        }
    }
}
