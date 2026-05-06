package com.daiwenhao.innovationcreditbackend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.daiwenhao.innovationcreditbackend.entity.CreditApplication;
import com.daiwenhao.innovationcreditbackend.entity.CreditRule;
import com.daiwenhao.innovationcreditbackend.entity.Student;
import com.daiwenhao.innovationcreditbackend.entity.User;
import com.daiwenhao.innovationcreditbackend.entity.dto.CreditListDTO;
import com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO;
import com.daiwenhao.innovationcreditbackend.service.CreditApplicationService;
import com.daiwenhao.innovationcreditbackend.service.CreditRuleService;
import com.daiwenhao.innovationcreditbackend.service.StudentService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学分申请控制器
 * 负责处理学分申请相关的HTTP请求，包括申请校内活动学分、申请校外活动学分、查询申请记录等操作
 */
@RestController
@RequestMapping({"/credit-application", "/api/credit-application"})
public class CreditApplicationController {

    @Resource
    private CreditApplicationService creditApplicationService;
    
    @Resource
    private StudentService studentService;
    
    @Resource
    private CreditRuleService creditRuleService;

    /**
     * 申请校内活动学分
     * @param data 包含学生ID和活动ID的数据
     * @return 申请结果
     */
    @PostMapping("/internal")
    public ResponseVO applyForInternalActivity(@RequestBody Map<String, Object> data) {
        String studentId = (String) data.get("studentId");
        Object activityIdObj = data.get("activityId");
        Long activityId;
        if (activityIdObj instanceof Integer) {
            activityId = ((Integer) activityIdObj).longValue();
        } else {
            activityId = (Long) activityIdObj;
        }
        boolean result = creditApplicationService.applyForInternalActivity(studentId, activityId);
        return ResponseVO.success(result);
    }

    /**
     * 申请校外活动学分
     * @param application 学分申请对象
     * @return 申请结果
     */
    @PostMapping("/external")
    public ResponseVO applyForExternalActivity(@RequestBody CreditApplication application) {
        return applyForExternalActivity(application, null);
    }
    
    /**
     * 申请校外活动学分（支持指定获奖名次）
     * @param application 学分申请对象
     * @param rankName 获奖名次（可选）
     * @return 申请结果
     */
    @PostMapping("/external-with-rank")
    public ResponseVO applyForExternalActivity(@RequestBody CreditApplication application,
                                          @RequestParam(required = false) String rankName) {
        // 从当前登录用户中获取学生信息
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof User) {
            User user = (User) principal;
            application.setStudentId(user.getStudentId());
        } else {
            // 如果不是User类型，可能是JWT token字符串，需要通过其他方式获取学生信息
            // 这里简化处理，假设前端已经传递了studentId
            if (application.getStudentId() == null || application.getStudentId().trim().isEmpty()) {
                return ResponseVO.error("学生ID不能为空");
            }
        }
        boolean result = creditApplicationService.applyForExternalActivity(application, rankName);
        return ResponseVO.success(result);
    }

    /**
     * 撤回学分申请
     * @param id 申请ID
     * @return 撤回结果
     */
    @PostMapping("/withdraw/{id}")
    public ResponseVO withdrawApplication(@PathVariable Long id) {
        boolean result = creditApplicationService.withdrawApplication(id);
        return ResponseVO.success(result);
    }

    /**
     * 重新提交学分申请
     * @param application 学分申请对象
     * @return 提交结果
     */
    @PostMapping("/resubmit")
    public ResponseVO resubmitApplication(@RequestBody CreditApplication application) {
        boolean result = creditApplicationService.resubmitApplication(application);
        return ResponseVO.success(result);
    }
    
    /**
     * 修改驳回的学分申请
     * @param application 学分申请对象
     * @return 修改结果
     */
    @PostMapping("/modify")
    public ResponseVO modifyRejectedApplication(@RequestBody CreditApplication application) {
        return modifyRejectedApplication(application, null);
    }
    
    /**
     * 修改驳回的学分申请（支持指定获奖名次）
     * @param application 学分申请对象
     * @param rankName 获奖名次（可选）
     * @return 修改结果
     */
    @PostMapping("/modify-with-rank")
    public ResponseVO modifyRejectedApplication(@RequestBody CreditApplication application,
                                           @RequestParam(required = false) String rankName) {
        boolean result = creditApplicationService.modifyRejectedApplication(application, rankName);
        return ResponseVO.success(result);
    }
    
    /**
     * 更新学分申请信息
     * @param application 学分申请对象
     * @return 更新结果
     */
    @PutMapping("/update")
    public ResponseVO updateApplication(@RequestBody CreditApplication application) {
        boolean result = creditApplicationService.updateById(application);
        return ResponseVO.success(result);
    }

    /**
     * 获取学生的学分申请记录（只返回审核通过和免审核的记录）
     * @param studentId 学生ID
     * @return 学分申请记录列表和总学分
     */
    @GetMapping("/student/{studentId}")
    public ResponseVO getStudentApplications(@PathVariable String studentId) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof User) {
            User user = (User) principal;
            if ("student".equals(user.getRole())) {
                // 学生只能访问自己的学分申请记录
                if (!user.getStudentId().equals(studentId)) {
                    return ResponseVO.error("无权访问其他学生的学分申请记录");
                }
            } else if ("college".equals(user.getRole())) {
                // 辅导员只能访问本学院学生的学分申请记录
                // 这里需要检查studentId对应的学生是否属于当前辅导员的学院
                // 简化处理，实际应该通过服务层查询
            }
        }
        List<CreditApplication> applications = creditApplicationService.getStudentApplications(studentId);
        // 获取学生总学分
        com.daiwenhao.innovationcreditbackend.entity.Student student = studentService.getByStudentId(studentId);
        Double totalCredit = student != null ? student.getTotalCredit() : 0.0;
        // 构建返回数据
        com.daiwenhao.innovationcreditbackend.entity.dto.CreditListDTO creditListDTO = new com.daiwenhao.innovationcreditbackend.entity.dto.CreditListDTO();
        creditListDTO.setApplications(applications);
        creditListDTO.setTotalCredit(totalCredit);
        return ResponseVO.success(creditListDTO);
    }
    
    /**
     * 获取学生的所有学分申请记录
     * @param studentId 学生ID
     * @return 学分申请记录列表
     */
    @GetMapping("/student/{studentId}/all")
    public ResponseVO getAllStudentApplications(@PathVariable String studentId) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof User) {
            User user = (User) principal;
            if ("student".equals(user.getRole())) {
                // 学生只能访问自己的学分申请记录
                if (!user.getStudentId().equals(studentId)) {
                    return ResponseVO.error("无权访问其他学生的学分申请记录");
                }
            } else if ("college".equals(user.getRole())) {
                // 辅导员只能访问本学院学生的学分申请记录
                // 这里需要检查studentId对应的学生是否属于当前辅导员的学院
                // 简化处理，实际应该通过服务层查询
            }
        }
        List<CreditApplication> applications = creditApplicationService.getAllStudentApplications(studentId);
        return ResponseVO.success(applications);
    }

    /**
     * 获取学院的学分申请记录
     * @param collegeId 学院ID
     * @return 学分申请记录列表
     */
    @GetMapping("/college/{collegeId}")
    public ResponseVO getCollegeApplications(@PathVariable Long collegeId) {
        List<CreditApplication> applications = creditApplicationService.getCollegeApplications(collegeId);
        return ResponseVO.success(applications);
    }

    /**
     * 获取学校的学分申请记录
     * @return 学分申请记录列表
     */
    @GetMapping("/school")
    public ResponseVO getSchoolApplications() {
        List<CreditApplication> applications = creditApplicationService.getSchoolApplications();
        return ResponseVO.success(applications);
    }

    /**
     * 查询学分申请记录
     * @param conditions 查询条件
     * @return 学分申请记录列表
     */
    @PostMapping("/query")
    public ResponseVO queryApplications(@RequestBody Map<String, Object> conditions) {
        List<CreditApplication> applications = creditApplicationService.queryApplications(conditions);
        return ResponseVO.success(applications);
    }

    /**
     * 分页获取学分申请记录
     * @param current 当前页码
     * @param size 每页大小
     * @return 分页数据
     */
    @GetMapping("/page")
    public ResponseVO getPage(@RequestParam Integer current, @RequestParam Integer size) {
        IPage<CreditApplication> page = creditApplicationService.page(new Page<>(current, size));
        return ResponseVO.success(page);
    }

    /**
     * 根据ID获取学分申请记录
     * @param id 申请ID
     * @return 学分申请记录
     */
    @GetMapping("/{id}")
    public ResponseVO getById(@PathVariable Long id) {
        CreditApplication application = creditApplicationService.getById(id);
        return ResponseVO.success(application);
    }

    /**
     * 根据ID获取学分申请记录详情
     * @param id 申请ID
     * @return 学分申请记录
     */
    @GetMapping("/detail/{id}")
    public ResponseVO getApplyDetail(@PathVariable Long id) {
        CreditApplication application = creditApplicationService.getById(id);
        if (application == null) {
            return ResponseVO.error("申请记录不存在");
        }
        
        // 构建包含学生信息的AuditDTO
        com.daiwenhao.innovationcreditbackend.entity.dto.AuditDTO auditDTO = new com.daiwenhao.innovationcreditbackend.entity.dto.AuditDTO();
        
        // 设置申请信息
        auditDTO.setId(application.getId());
        auditDTO.setStudentId(application.getStudentId());
        auditDTO.setActivityName(application.getActivityName());
        auditDTO.setActivityType(application.getActivityType());
        auditDTO.setLevel(application.getLevel());
        auditDTO.setOrganizer(application.getOrganizer());
        auditDTO.setParticipationTime(application.getParticipationTime());
        auditDTO.setApplyCredit(application.getApplyCredit());
        auditDTO.setRole(application.getRole());
        auditDTO.setProofPath(application.getProofPath());
        auditDTO.setAuditStatus(application.getAuditStatus());
        auditDTO.setAuditLevel(application.getAuditLevel());
        auditDTO.setApplyTime(application.getApplyTime());
        auditDTO.setStatus(application.getStatus());
        
        // 获取学生信息
        com.daiwenhao.innovationcreditbackend.entity.Student student = studentService.getByStudentId(application.getStudentId());
        if (student != null) {
            auditDTO.setStudentName(student.getName());
            auditDTO.setMajor(student.getMajor());
            auditDTO.setClassName(student.getClassName());
        }
        
        return ResponseVO.success(auditDTO);
    }
    
    /**
     * 删除学分申请
     * @param id 申请ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public ResponseVO deleteApplication(@PathVariable Long id) {
        boolean result = creditApplicationService.deleteApplication(id);
        return ResponseVO.success(result);
    }
    
    /**
     * 获取当前登录学生的学分列表
     * @return 学分申请记录列表和总学分
     */
    @GetMapping("/list")
    public ResponseVO getCreditList() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof User) {
            User user = (User) principal;
            String studentId = user.getStudentId();
            if (studentId == null || studentId.trim().isEmpty()) {
                return ResponseVO.error("学生ID不能为空");
            }
            List<CreditApplication> applications = creditApplicationService.getStudentApplications(studentId);
            // 获取学生总学分
            Student student = studentService.getByStudentId(studentId);
            Double totalCredit = student != null ? student.getTotalCredit() : 0.0;
            // 构建返回数据
            CreditListDTO creditListDTO = new CreditListDTO();
            creditListDTO.setApplications(applications);
            creditListDTO.setTotalCredit(totalCredit);
            return ResponseVO.success(creditListDTO);
        } else {
            return ResponseVO.error("用户未登录");
        }
    }
    
    /**
     * 根据活动类型、级别和获奖名次计算应申请的学分
     * @param activityType 活动类型
     * @param level 活动级别
     * @param rankName 获奖名次
     * @return 应申请的学分
     */
    @GetMapping("/calculate-credit")
    public ResponseVO calculateCredit(@RequestParam String activityType,
                                  @RequestParam String level,
                                  @RequestParam String rankName) {
        CreditRule creditRule = creditRuleService.getCreditRule(activityType, level, rankName);
        Map<String, Object> result = new HashMap<>();
        if (creditRule != null) {
            result.put("credit", creditRule.getCredit());
            result.put("creditRule", creditRule);
            return ResponseVO.success(result);
        } else {
            result.put("credit", 0.0);
            result.put("creditRule", null);
            ResponseVO vo = ResponseVO.error("未找到对应的学分规则");
            vo.setData(result);
            return vo;
        }
    }
}
