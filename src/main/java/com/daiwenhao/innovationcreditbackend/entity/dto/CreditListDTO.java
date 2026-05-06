package com.daiwenhao.innovationcreditbackend.entity.dto;

import com.daiwenhao.innovationcreditbackend.entity.CreditApplication;

import java.util.List;

/**
 * 学分列表DTO
 * 用于返回学生的学分申请记录和总学分
 */
public class CreditListDTO {

    /**
     * 学分申请记录列表
     */
    private List<CreditApplication> applications;

    /**
     * 总学分
     */
    private Double totalCredit;

    // Getters and Setters
    public List<CreditApplication> getApplications() {
        return applications;
    }

    public void setApplications(List<CreditApplication> applications) {
        this.applications = applications;
    }

    public Double getTotalCredit() {
        return totalCredit;
    }

    public void setTotalCredit(Double totalCredit) {
        this.totalCredit = totalCredit;
    }
}
