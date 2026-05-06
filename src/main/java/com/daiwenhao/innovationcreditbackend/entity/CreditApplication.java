package com.daiwenhao.innovationcreditbackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * 学分申请实体类
 * 对应数据库中的credit_application表，用于存储学生的学分申请信息
 */
@TableName("credit_application")
public class CreditApplication implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 申请ID，自增主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 学生学号，关联到student表的studentId字段
     */
    private String studentId;
    
    /**
     * 活动ID，校内活动关联到activity表的主键
     */
    private Long activityId;
    
    /**
     * 活动名称，校外活动直接填写
     */
    private String activityName;
    
    /**
     * 活动类型，如科技创新、社会实践等
     */
    private String activityType;
    
    /**
     * 级别，如校级、省级、国家级等
     */
    private String level;
    
    /**
     * 主办方，活动的组织单位
     */
    private String organizer;
    
    /**
     * 参与时间，学生参与活动的时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date participationTime;
    
    /**
     * 申请学分，学生申请的学分数量
     */
    private Double applyCredit;
    
    /**
     * 个人角色，学生在活动中的角色
     */
    private String role;
    
    /**
     * 佐证材料路径，存储佐证材料的文件路径
     */
    private String proofPath;
    
    /**
     * 审核状态：0-待审核，1-审核中，2-通过，3-驳回
     */
    private Integer auditStatus;
    
    /**
     * 审核层级：1-学院端，2-学校端
     */
    private Integer auditLevel;
    
    /**
     * 所属学院ID，关联到college表的主键
     */
    private Long collegeId;
    
    /**
     * 学院审批人账号（关联user表username）
     */
    private String collegeAuditorUsername;
    
    /**
     * 学校审批人账号（关联user表username）
     */
    private String schoolAuditorUsername;
    
    /**
     * 学院审批时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date collegeAuditTime;
    
    /**
     * 学院审批意见
     */
    private String collegeAuditOpinion;
    
    /**
     * 学校审批时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date schoolAuditTime;
    
    /**
     * 学校审批意见
     */
    private String schoolAuditOpinion;
    
    /**
     * 审核时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date auditTime;
    
    /**
     * 审核意见
     */
    private String auditOpinion;
    
    /**
     * 申请时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date applyTime;
    
    /**
     * 最终状态：0-进行中，1-完成，2-终止
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    private Date createdAt;
    
    /**
     * 更新时间
     */
    private Date updatedAt;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public Long getActivityId() {
        return activityId;
    }

    public void setActivityId(Long activityId) {
        this.activityId = activityId;
    }

    public String getActivityName() {
        return activityName;
    }

    public void setActivityName(String activityName) {
        this.activityName = activityName;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getOrganizer() {
        return organizer;
    }

    public void setOrganizer(String organizer) {
        this.organizer = organizer;
    }

    public Date getParticipationTime() {
        return participationTime;
    }

    public void setParticipationTime(Date participationTime) {
        this.participationTime = participationTime;
    }

    public Double getApplyCredit() {
        return applyCredit;
    }

    public void setApplyCredit(Double applyCredit) {
        this.applyCredit = applyCredit;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getProofPath() {
        return proofPath;
    }

    public void setProofPath(String proofPath) {
        this.proofPath = proofPath;
    }

    public Integer getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public Integer getAuditLevel() {
        return auditLevel;
    }

    public void setAuditLevel(Integer auditLevel) {
        this.auditLevel = auditLevel;
    }

    public Long getCollegeId() {
        return collegeId;
    }

    public void setCollegeId(Long collegeId) {
        this.collegeId = collegeId;
    }

    public String getCollegeAuditorUsername() {
        return collegeAuditorUsername;
    }

    public void setCollegeAuditorUsername(String collegeAuditorUsername) {
        this.collegeAuditorUsername = collegeAuditorUsername;
    }

    public String getSchoolAuditorUsername() {
        return schoolAuditorUsername;
    }

    public void setSchoolAuditorUsername(String schoolAuditorUsername) {
        this.schoolAuditorUsername = schoolAuditorUsername;
    }

    public Date getCollegeAuditTime() {
        return collegeAuditTime;
    }

    public void setCollegeAuditTime(Date collegeAuditTime) {
        this.collegeAuditTime = collegeAuditTime;
    }

    public String getCollegeAuditOpinion() {
        return collegeAuditOpinion;
    }

    public void setCollegeAuditOpinion(String collegeAuditOpinion) {
        this.collegeAuditOpinion = collegeAuditOpinion;
    }

    public Date getSchoolAuditTime() {
        return schoolAuditTime;
    }

    public void setSchoolAuditTime(Date schoolAuditTime) {
        this.schoolAuditTime = schoolAuditTime;
    }

    public String getSchoolAuditOpinion() {
        return schoolAuditOpinion;
    }

    public void setSchoolAuditOpinion(String schoolAuditOpinion) {
        this.schoolAuditOpinion = schoolAuditOpinion;
    }

    public Date getAuditTime() {
        return auditTime;
    }

    public void setAuditTime(Date auditTime) {
        this.auditTime = auditTime;
    }

    public String getAuditOpinion() {
        return auditOpinion;
    }

    public void setAuditOpinion(String auditOpinion) {
        this.auditOpinion = auditOpinion;
    }

    public Date getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(Date applyTime) {
        this.applyTime = applyTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}
