package com.daiwenhao.innovationcreditbackend.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * 审核数据传输对象
 * 用于向前端传递审核相关的详细信息
 */
public class AuditDTO {

    private Long id;
    private String studentId;
    private String studentName;
    private String major;
    private String className;
    private Long activityId;
    private String activityName;
    private String activityType;
    private String level;
    private String organizer;
    private Date participationTime;
    private Double applyCredit;
    private String role;
    private String proofPath;
    private Integer auditStatus;
    private Integer auditLevel;
    private Long collegeId;
    private String collegeAuditorUsername;
    private String schoolAuditorUsername;
    private Date collegeAuditTime;
    private String collegeAuditOpinion;
    private Date schoolAuditTime;
    private String schoolAuditOpinion;
    private Date auditTime;
    private String auditOpinion;
    private Date applyTime;
    private Integer status;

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

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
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
}
