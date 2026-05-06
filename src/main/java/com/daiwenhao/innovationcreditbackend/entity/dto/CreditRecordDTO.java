package com.daiwenhao.innovationcreditbackend.entity.dto;

import java.util.Date;

/**
 * 学分记录数据传输对象
 * 用于向前端传递单个学分记录的信息
 */
public class CreditRecordDTO {

    private String activityName;
    private Double creditValue;
    private Integer auditStatus;
    private Date applyTime;

    // Getters and Setters
    public String getActivityName() {
        return activityName;
    }

    public void setActivityName(String activityName) {
        this.activityName = activityName;
    }

    public Double getCreditValue() {
        return creditValue;
    }

    public void setCreditValue(Double creditValue) {
        this.creditValue = creditValue;
    }

    public Integer getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public Date getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(Date applyTime) {
        this.applyTime = applyTime;
    }
}
