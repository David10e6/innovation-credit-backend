package com.daiwenhao.innovationcreditbackend.entity.dto;

import java.util.List;

public class AuditTrendDTO {
    private List<String> dates;
    private List<Integer> passedCount;
    private List<Integer> pendingCount;

    public List<String> getDates() {
        return dates;
    }

    public void setDates(List<String> dates) {
        this.dates = dates;
    }

    public List<Integer> getPassedCount() {
        return passedCount;
    }

    public void setPassedCount(List<Integer> passedCount) {
        this.passedCount = passedCount;
    }

    public List<Integer> getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(List<Integer> pendingCount) {
        this.pendingCount = pendingCount;
    }
}