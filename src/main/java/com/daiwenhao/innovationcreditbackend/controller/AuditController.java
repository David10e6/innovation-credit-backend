package com.daiwenhao.innovationcreditbackend.controller;

import com.daiwenhao.innovationcreditbackend.entity.CreditApplication;
import com.daiwenhao.innovationcreditbackend.entity.User;
import com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO;
import com.daiwenhao.innovationcreditbackend.service.AuditService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 审核管理控制器
 * 负责处理学分申请审核相关的HTTP请求，包括学院审核、学校审核、查询待审核记录等操作
 */
@RestController
@RequestMapping("/audit")
public class AuditController {

    @Resource
    private AuditService auditService;

    /**
     * 学院审核学分申请
     * @param data 包含审核信息的数据
     * @return 审核结果
     */
    @PostMapping("/college")
    public ResponseVO auditCollegeApplication(@RequestBody Map<String, Object> data) {
        // 权限检查
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        if (!"college".equals(user.getRole())) {
            return ResponseVO.error("只有学院管理员有权限进行审核");
        }

        Long id = parseLong(data.get("id"));
        Integer status = parseInt(data.get("status"));
        String opinion = (String) data.get("opinion");
        // 从当前登录用户中获取auditorId
        Long auditorId = user.getId();
        String auditorName = (String) data.get("auditorName");
        
        // 如果前端传递了auditorName，使用前端传递的值，否则使用用户的真实姓名
        if (auditorName == null || auditorName.isEmpty()) {
            auditorName = user.getName();
        }
        
        boolean result = auditService.auditCollegeApplication(id, status, opinion, auditorId, auditorName);
        return ResponseVO.success(result);
    }
    
    /**
     * 将对象转换为Integer类型
     * @param value 要转换的对象
     * @return 转换后的Integer值
     */
    private Integer parseInt(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Integer) {
            return (Integer) value;
        }
        if (value instanceof Long) {
            return ((Long) value).intValue();
        }
        if (value instanceof String) {
            return Integer.parseInt((String) value);
        }
        return null;
    }

    /**
     * 学校审核学分申请
     * @param data 包含审核信息的数据
     * @return 审核结果
     */
    @PostMapping("/school")
    public ResponseVO auditSchoolApplication(@RequestBody Map<String, Object> data) {
        // 权限检查
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        if (!"school".equals(user.getRole())) {
            return ResponseVO.error("只有学校管理员有权限进行审核");
        }

        Long id = parseLong(data.get("id"));
        Integer status = parseInt(data.get("status"));
        String opinion = (String) data.get("opinion");
        Long auditorId = parseLong(data.get("auditorId"));
        String auditorName = (String) data.get("auditorName");
        boolean result = auditService.auditSchoolApplication(id, status, opinion, auditorId, auditorName);
        return ResponseVO.success(result);
    }
    
    /**
     * 将对象转换为Long类型
     * @param value 要转换的对象
     * @return 转换后的Long值
     */
    private Long parseLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Long) {
            return (Long) value;
        }
        if (value instanceof Integer) {
            return ((Integer) value).longValue();
        }
        if (value instanceof String) {
            return Long.parseLong((String) value);
        }
        return null;
    }

    /**
     * 获取学院待审核的学分申请
     * @param collegeId 学院ID
     * @return 待审核的学分申请列表
     */
    @GetMapping("/college/pending/{collegeId}")
    public ResponseVO getCollegePendingApplications(@PathVariable Long collegeId) {
        // 权限检查
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        if (!"college".equals(user.getRole())) {
            return ResponseVO.error("只有学院管理员有权限查看待审核列表");
        }

        List<CreditApplication> applications = auditService.getCollegePendingApplications(collegeId);
        return ResponseVO.success(applications);
    }
    
    /**
     * 获取学院待审核的学分申请（带学生信息）
     * @param collegeId 学院ID
     * @return 待审核的学分申请列表
     */
    @GetMapping("/college/pending-with-info/{collegeId}")
    public ResponseVO getCollegePendingApplicationsWithStudentInfo(@PathVariable Long collegeId) {
        // 权限检查
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        if (!"college".equals(user.getRole())) {
            return ResponseVO.error("只有学院管理员有权限查看待审核列表");
        }

        List<com.daiwenhao.innovationcreditbackend.entity.dto.AuditDTO> applications = auditService.getCollegePendingApplicationsWithStudentInfo(collegeId);
        return ResponseVO.success(applications);
    }

    /**
     * 获取学校待审核的学分申请
     * @return 待审核的学分申请列表
     */
    @GetMapping("/school/pending")
    public ResponseVO getSchoolPendingApplications() {
        // 权限检查
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        if (!"school".equals(user.getRole())) {
            return ResponseVO.error("只有学校管理员有权限查看待审核列表");
        }

        List<CreditApplication> applications = auditService.getSchoolPendingApplications();
        return ResponseVO.success(applications);
    }

    /**
     * 获取已审核的学分申请
     * @param conditions 查询条件
     * @return 已审核的学分申请列表
     */
    @PostMapping("/audited")
    public ResponseVO getAuditedApplications(@RequestBody Map<String, Object> conditions) {
        // 权限检查
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        if (!"school".equals(user.getRole()) && !"college".equals(user.getRole())) {
            return ResponseVO.error("只有学校管理员和辅导员有权限查看已审核列表");
        }

        List<CreditApplication> applications = auditService.getAuditedApplications(conditions);
        return ResponseVO.success(applications);
    }

    /**
     * 发送审核提醒
     * @return 操作结果
     */
    @PostMapping("/reminder")
    public ResponseVO sendAuditReminder() {
        // 权限检查
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        if (!"school".equals(user.getRole())) {
            return ResponseVO.error("只有学校管理员有权限发送审核提醒");
        }

        auditService.sendAuditReminder();
        return ResponseVO.success();
    }

    /**
     * 最终审核学分申请
     * @param data 包含审核信息的数据
     * @return 审核结果
     */
    @PostMapping("/final")
    public ResponseVO finalAuditApplication(@RequestBody Map<String, Object> data) {
        // 权限检查
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        if (!"school".equals(user.getRole())) {
            return ResponseVO.error("只有学校管理员有权限进行终审");
        }

        Long id = parseLong(data.get("id"));
        Integer status = parseInt(data.get("status"));
        String opinion = (String) data.get("opinion");
        Long auditorId = parseLong(data.get("auditorId"));
        String auditorName = (String) data.get("auditorName");
        boolean result = auditService.finalAuditApplication(id, status, opinion, auditorId, auditorName);
        return ResponseVO.success(result);
    }

    /**
     * 获取待终审的学分申请
     * @return 待终审的学分申请列表
     */
    @GetMapping("/final/pending")
    public ResponseVO getFinalPendingApplications() {
        // 权限检查
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        if (!"school".equals(user.getRole())) {
            return ResponseVO.error("只有学校管理员有权限查看待终审列表");
        }

        List<CreditApplication> applications = auditService.getFinalPendingApplications();
        return ResponseVO.success(applications);
    }
}
