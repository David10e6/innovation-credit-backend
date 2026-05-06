package com.daiwenhao.innovationcreditbackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.daiwenhao.innovationcreditbackend.entity.CreditApplication;
import com.daiwenhao.innovationcreditbackend.entity.Student;
import com.daiwenhao.innovationcreditbackend.service.AuditService;
import com.daiwenhao.innovationcreditbackend.service.CreditApplicationService;
import com.daiwenhao.innovationcreditbackend.service.CreditStatsService;
import com.daiwenhao.innovationcreditbackend.service.StudentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 审核服务实现类
 * 负责处理学分申请审核相关的业务逻辑，包括学院审核、学校审核、查询待审核记录等操作
 */
@Service
public class AuditServiceImpl implements AuditService {

    @Resource
    private CreditApplicationService creditApplicationService;

    @Resource
    private StudentService studentService;

    @Resource
    private CreditStatsService creditStatsService;

    @Override
    @Transactional
    public boolean auditCollegeApplication(Long id, Integer status, String opinion, Long auditorId, String auditorName) {
        CreditApplication application = creditApplicationService.getById(id);
        if (application == null || application.getAuditStatus() != 0 || application.getAuditLevel() != 1) {
            return false;
        }

        // 更新审核状态
        if (status == 2) {
            // 审核通过，进入学校管理员审核
            application.setAuditStatus(1); // 审核中
            application.setAuditLevel(2); // 学校级别审核
        } else if (status == 3) {
            // 审核驳回
            application.setAuditStatus(3); // 驳回
            // 不修改audit_level
        }
        application.setCollegeAuditOpinion(opinion);
        application.setCollegeAuditorUsername(auditorName); // 这里使用username作为审批人账号
        application.setCollegeAuditTime(new Date());
        application.setAuditTime(new Date());
        // 忽略对status字段的修改

        boolean result = creditApplicationService.updateById(application);

        return result;
    }

    @Override
    @Transactional
    public boolean auditSchoolApplication(Long id, Integer status, String opinion, Long auditorId, String auditorName) {
        CreditApplication application = creditApplicationService.getById(id);
        if (application == null || application.getAuditStatus() != 1 || application.getAuditLevel() != 2) {
            return false;
        }

        // 更新审核状态
        if (status == 2) {
            // 审核通过
            application.setAuditStatus(2); // 通过
        } else if (status == 3) {
            // 审核驳回
            application.setAuditStatus(3); // 驳回
            // 不修改audit_level
        }
        application.setSchoolAuditOpinion(opinion);
        application.setSchoolAuditorUsername(auditorName); // 这里使用username作为审批人账号
        application.setSchoolAuditTime(new Date());
        application.setAuditTime(new Date());
        // 忽略对status字段的修改

        boolean result = creditApplicationService.updateById(application);
        if (result) {
            // 审核通过时同步学生学分
            if (status == 2) {
                String studentId = application.getStudentId();
                creditStatsService.syncStudentCredit(studentId);
                
                // 更新学生表total_credit字段
                com.daiwenhao.innovationcreditbackend.entity.Student student = studentService.getByStudentId(studentId);
                if (student != null) {
                    double currentTotalCredit = student.getTotalCredit() != null ? student.getTotalCredit() : 0.0;
                    double newTotalCredit = currentTotalCredit + application.getApplyCredit();
                    student.setTotalCredit(newTotalCredit);
                    studentService.updateById(student);
                }
            }
        }

        return result;
    }

    @Override
    public List<CreditApplication> getCollegePendingApplications(Long collegeId) {
        QueryWrapper<CreditApplication> wrapper = new QueryWrapper<>();
        wrapper.eq("college_id", collegeId);
        wrapper.eq("audit_status", 0);
        wrapper.eq("audit_level", 1);
        wrapper.orderByAsc("apply_time");
        return creditApplicationService.list(wrapper);
    }
    
    @Override
    public List<com.daiwenhao.innovationcreditbackend.entity.dto.AuditDTO> getCollegePendingApplicationsWithStudentInfo(Long collegeId) {
        List<CreditApplication> applications = getCollegePendingApplications(collegeId);
        List<com.daiwenhao.innovationcreditbackend.entity.dto.AuditDTO> auditDTOs = new java.util.ArrayList<>();
        
        for (CreditApplication application : applications) {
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
            
            auditDTOs.add(auditDTO);
        }
        
        return auditDTOs;
    }

    @Override
    public List<CreditApplication> getSchoolPendingApplications() {
        QueryWrapper<CreditApplication> wrapper = new QueryWrapper<>();
        wrapper.eq("audit_status", 1);
        wrapper.eq("audit_level", 2);
        wrapper.orderByAsc("apply_time");
        return creditApplicationService.list(wrapper);
    }

    @Override
    public List<CreditApplication> getAuditedApplications(Map<String, Object> conditions) {
        QueryWrapper<CreditApplication> wrapper = new QueryWrapper<>();
        wrapper.ne("audit_status", 0);

        if (conditions.containsKey("collegeId")) {
            wrapper.eq("college_id", conditions.get("collegeId"));
        }
        if (conditions.containsKey("auditStatus")) {
            wrapper.eq("audit_status", conditions.get("auditStatus"));
        }
        if (conditions.containsKey("startTime")) {
            wrapper.ge("audit_time", conditions.get("startTime"));
        }
        if (conditions.containsKey("endTime")) {
            wrapper.le("audit_time", conditions.get("endTime"));
        }

        wrapper.orderByDesc("audit_time");
        return creditApplicationService.list(wrapper);
    }

    @Override
    public void sendAuditReminder() {
        // 扫描待审核记录
        QueryWrapper<CreditApplication> wrapper = new QueryWrapper<>();
        wrapper.eq("audit_status", 0);
        List<CreditApplication> pendingApplications = creditApplicationService.list(wrapper);

        // 这里可以实现消息推送逻辑，目前仅预留接口
        System.out.println("待审核记录数量：" + pendingApplications.size());
    }

    @Override
    @Transactional
    public boolean finalAuditApplication(Long id, Integer status, String opinion, Long auditorId, String auditorName) {
        CreditApplication application = creditApplicationService.getById(id);
        if (application == null || application.getAuditStatus() != 1 || application.getAuditLevel() != 2) {
            return false;
        }

        // 更新审核状态
        application.setAuditStatus(status);
        application.setSchoolAuditOpinion(opinion);
        application.setSchoolAuditorUsername(auditorName); // 这里使用username作为审批人账号
        application.setSchoolAuditTime(new Date());
        application.setAuditTime(new Date());
        // 忽略对status字段的修改

        boolean result = creditApplicationService.updateById(application);
        if (result) {
            // 审核通过时同步学生学分
            if (status == 2) {
                String studentId = application.getStudentId();
                creditStatsService.syncStudentCredit(studentId);
                
                // 更新学生表total_credit字段
                com.daiwenhao.innovationcreditbackend.entity.Student student = studentService.getByStudentId(studentId);
                if (student != null) {
                    double currentTotalCredit = student.getTotalCredit() != null ? student.getTotalCredit() : 0.0;
                    double newTotalCredit = currentTotalCredit + application.getApplyCredit();
                    student.setTotalCredit(newTotalCredit);
                    studentService.updateById(student);
                }
            }
        }

        return result;
    }

    @Override
    public List<CreditApplication> getFinalPendingApplications() {
        QueryWrapper<CreditApplication> wrapper = new QueryWrapper<>();
        wrapper.eq("audit_status", 1); // 修改为1，表示待学校审核
        wrapper.eq("audit_level", 2); // 保持为2，表示学校级别审核
        wrapper.orderByAsc("apply_time");
        return creditApplicationService.list(wrapper);
    }
}
