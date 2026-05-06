package com.daiwenhao.innovationcreditbackend.entity.dto;

public class AdminStatsOverviewDTO {
    private int totalStudents;
    private double totalCredits;
    private double avgCredits;
    private float passRate;
    private int pendingAudits;
    private int activeActivities;

    public int getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(int totalStudents) {
        this.totalStudents = totalStudents;
    }

    public double getTotalCredits() {
        return totalCredits;
    }

    public void setTotalCredits(double totalCredits) {
        this.totalCredits = totalCredits;
    }

    public double getAvgCredits() {
        return avgCredits;
    }

    public void setAvgCredits(double avgCredits) {
        this.avgCredits = avgCredits;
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

    public int getActiveActivities() {
        return activeActivities;
    }

    public void setActiveActivities(int activeActivities) {
        this.activeActivities = activeActivities;
    }
}