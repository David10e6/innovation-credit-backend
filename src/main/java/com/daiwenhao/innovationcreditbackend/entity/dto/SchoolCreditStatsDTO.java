package com.daiwenhao.innovationcreditbackend.entity.dto;

import java.util.List;
import java.util.Map;

/**
 * 学校学分统计数据传输对象
 * 用于向前端传递学校学分统计相关的信息
 */
public class SchoolCreditStatsDTO {

    private double totalCredit;
    private double averageCredit;
    private int studentCount;
    private double passRate;
    private Map<String, Double> collegeAverageCredit;
    private Map<String, Double> gradeDistribution;
    private Map<String, Double> majorDistribution;
    private Map<String, Object> collegeComparison;
    private Map<String, Object> activitySummary;
    private Map<String, Object> auditEfficiency;
    private List<CollegePassRateDTO> collegePassRates;
    private Map<Long, List<CreditTypeDistributionDTO>> collegeCreditTypeDistribution;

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

    public double getPassRate() {
        return passRate;
    }

    public void setPassRate(double passRate) {
        this.passRate = passRate;
    }

    public Map<String, Double> getCollegeAverageCredit() {
        return collegeAverageCredit;
    }

    public void setCollegeAverageCredit(Map<String, Double> collegeAverageCredit) {
        this.collegeAverageCredit = collegeAverageCredit;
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

    public Map<String, Object> getCollegeComparison() {
        return collegeComparison;
    }

    public void setCollegeComparison(Map<String, Object> collegeComparison) {
        this.collegeComparison = collegeComparison;
    }

    public Map<String, Object> getActivitySummary() {
        return activitySummary;
    }

    public void setActivitySummary(Map<String, Object> activitySummary) {
        this.activitySummary = activitySummary;
    }

    public Map<String, Object> getAuditEfficiency() {
        return auditEfficiency;
    }

    public void setAuditEfficiency(Map<String, Object> auditEfficiency) {
        this.auditEfficiency = auditEfficiency;
    }

    public List<CollegePassRateDTO> getCollegePassRates() {
        return collegePassRates;
    }

    public void setCollegePassRates(List<CollegePassRateDTO> collegePassRates) {
        this.collegePassRates = collegePassRates;
    }

    public Map<Long, List<CreditTypeDistributionDTO>> getCollegeCreditTypeDistribution() {
        return collegeCreditTypeDistribution;
    }

    public void setCollegeCreditTypeDistribution(Map<Long, List<CreditTypeDistributionDTO>> collegeCreditTypeDistribution) {
        this.collegeCreditTypeDistribution = collegeCreditTypeDistribution;
    }
}
