package com.daiwenhao.innovationcreditbackend.service;

import com.daiwenhao.innovationcreditbackend.entity.CreditApplication;
import com.daiwenhao.innovationcreditbackend.entity.dto.AuditDTO;

import java.util.List;
import java.util.Map;

/**
 * 审核服务接口
 * 定义学分申请审核相关的业务逻辑方法，包括学院审核、学校审核、获取待审核列表等操作
 */
public interface AuditService {

    /**
     * 学院审核学分申请
     * @param id 申请ID
     * @param status 审核状态：0-待审核，1-免审通过，2-审核通过，3-驳回
     * @param opinion 审核意见
     * @param auditorId 审核人ID
     * @param auditorName 审核人姓名
     * @return 审核是否成功
     */
    boolean auditCollegeApplication(Long id, Integer status, String opinion, Long auditorId, String auditorName);
    
    /**
     * 学校审核学分申请
     * @param id 申请ID
     * @param status 审核状态：0-待审核，1-免审通过，2-审核通过，3-驳回
     * @param opinion 审核意见
     * @param auditorId 审核人ID
     * @param auditorName 审核人姓名
     * @return 审核是否成功
     */
    boolean auditSchoolApplication(Long id, Integer status, String opinion, Long auditorId, String auditorName);
    
    /**
     * 获取学院待审核的学分申请列表
     * @param collegeId 学院ID
     * @return 待审核的学分申请列表
     */
    List<CreditApplication> getCollegePendingApplications(Long collegeId);
    
    /**
     * 获取学院待审核的学分申请列表（带学生信息）
     * @param collegeId 学院ID
     * @return 待审核的学分申请列表
     */
    List<AuditDTO> getCollegePendingApplicationsWithStudentInfo(Long collegeId);
    
    /**
     * 获取学校待审核的学分申请列表
     * @return 待审核的学分申请列表
     */
    List<CreditApplication> getSchoolPendingApplications();
    
    /**
     * 获取已审核的学分申请列表
     * @param conditions 查询条件
     * @return 已审核的学分申请列表
     */
    List<CreditApplication> getAuditedApplications(Map<String, Object> conditions);
    
    /**
     * 发送审核提醒
     */
    void sendAuditReminder();
    
    /**
     * 最终审核学分申请
     * @param id 申请ID
     * @param status 审核状态：0-待审核，1-免审通过，2-审核通过，3-驳回
     * @param opinion 审核意见
     * @param auditorId 审核人ID
     * @param auditorName 审核人姓名
     * @return 审核是否成功
     */
    boolean finalAuditApplication(Long id, Integer status, String opinion, Long auditorId, String auditorName);
    
    /**
     * 获取最终待审核的学分申请列表
     * @return 待审核的学分申请列表
     */
    List<CreditApplication> getFinalPendingApplications();
}
