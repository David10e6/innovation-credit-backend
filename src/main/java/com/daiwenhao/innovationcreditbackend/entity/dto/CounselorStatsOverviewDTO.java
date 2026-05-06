package com.daiwenhao.innovationcreditbackend.entity.dto;

public class CounselorStatsOverviewDTO {
    private int totalStudents;
    private float passRate;
    private int pendingAudits;
    private double exemptCredits;

    public int getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(int totalStudents) {
        this.totalStudents = totalStudents;
    }

    public float getPassRate() {
        return passRate;
    }

    public void setPassRate(float passRate) {
        this.passRate = passRate;
    }

    public int getPendingAudits() {
        return pendingAudits;
    }

    public void setPendingAudits(int pendingAudits) {
        this.pendingAudits = pendingAudits;
    }

    public double getExemptCredits() {
        return exemptCredits;
    }

    public void setExemptCredits(double exemptCredits) {
        this.exemptCredits = exemptCredits;
    }
}