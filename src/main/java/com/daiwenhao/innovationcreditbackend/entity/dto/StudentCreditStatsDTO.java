package com.daiwenhao.innovationcreditbackend.entity.dto;

import com.daiwenhao.innovationcreditbackend.entity.CreditApplication;

import java.util.List;

/**
 * 学生学分统计数据传输对象
 * 用于向前端传递学生学分统计相关的信息
 */
public class StudentCreditStatsDTO {

    private double totalCredit;
    private double pendingCredit;
    private double rejectedCredit;
    private Double requiredCredit;
    private double progress;
    private List<CreditApplication> internalCredits;
    private List<CreditApplication> externalCredits;

    // Getters and Setters
    public double getTotalCredit() {
        return totalCredit;
    }

    public void setTotalCredit(double totalCredit) {
        this.totalCredit = totalCredit;
    }

    public double getPendingCredit() {
        return pendingCredit;
    }

    public void setPendingCredit(double pendingCredit) {
        this.pendingCredit = pendingCredit;
    }

    public double getRejectedCredit() {
        return rejectedCredit;
    }

    public void setRejectedCredit(double rejectedCredit) {
        this.rejectedCredit = rejectedCredit;
    }

    public Double getRequiredCredit() {
        return requiredCredit;
    }

    public void setRequiredCredit(Double requiredCredit) {
        this.requiredCredit = requiredCredit;
    }

    public double getProgress() {
        return progress;
    }

    public void setProgress(double progress) {
        this.progress = progress;
    }

    public List<CreditApplication> getInternalCredits() {
        return internalCredits;
    }

    public void setInternalCredits(List<CreditApplication> internalCredits) {
        this.internalCredits = internalCredits;
    }

    public List<CreditApplication> getExternalCredits() {
        return externalCredits;
    }

    public void setExternalCredits(List<CreditApplication> externalCredits) {
        this.externalCredits = externalCredits;
    }
}
