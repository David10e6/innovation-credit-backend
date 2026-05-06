package com.daiwenhao.innovationcreditbackend.dto;

public class Student {
    private String studentId;
    private String studentName;
    private String major;
    private String className;
    private Double totalCredit;
    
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
    
    public Double getTotalCredit() {
        return totalCredit;
    }
    
    public void setTotalCredit(Double totalCredit) {
        this.totalCredit = totalCredit;
    }
}
