package com.daiwenhao.innovationcreditbackend.entity.dto;

import java.util.Map;

/**
 * 学院学分统计数据传输对象
 * 用于向前端传递学院学分统计相关的信息
 */
public class CollegeCreditStatsDTO {

    private double totalCredit;
    private double averageCredit;
    private int studentCount;
    private Map<String, Double> gradeDistribution;
    private Map<String, Double> majorDistribution;
    private Map<String, Object> classComparison;
    private Map<String, Object> activityContribution;
    private Map<String, Object> auditData;

    // Getters and Setters
    public double getTotalCredit() {
        return totalCredit;
    }

    public void setTotalCredit(double totalCredit) {
        this.totalCredit = totalCredit;
    }

    public double getAverageCredit() {
        return averageCredit;
    }

    public void setAverageCredit(double averageCredit) {
        this.averageCredit = averageCredit;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(int studentCount) {
        this.studentCount = studentCount;
    }

    public Map<String, Double> getGradeDistribution() {
        return gradeDistribution;
    }

    public void setGradeDistribution(Map<String, Double> gradeDistribution) {
        this.gradeDistribution = gradeDistribution;
    }

    public Map<String, Double> getMajorDistribution() {
        return majorDistribution;
    }

    public void setMajorDistribution(Map<String, Double> majorDistribution) {
        this.majorDistribution = majorDistribution;
    }

    public Map<String, Object> getClassComparison() {
        return classComparison;
    }

    public void setClassComparison(Map<String, Object> classComparison) {
        this.classComparison = classComparison;
    }

    public Map<String, Object> getActivityContribution() {
        return activityContribution;
    }

    public void setActivityContribution(Map<String, Object> activityContribution) {
        this.activityContribution = activityContribution;
    }

    public Map<String, Object> getAuditData() {
        return auditData;
    }

    public void setAuditData(Map<String, Object> auditData) {
        this.auditData = auditData;
    }

    public double getPassRate() {
        return 0.0;
    }

    public void setPassRate(double passRate) {
        // 预留方法
    }
}
