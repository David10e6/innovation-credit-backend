package com.daiwenhao.innovationcreditbackend.entity.dto;

import java.util.List;

/**
 * 按班级分组的学生列表DTO
 * 用于向前端传递按班级分组的学生信息
 */
public class ClassStudentGroupDTO {

    /**
     * 年级
     */
    private Integer grade;

    /**
     * 班级名称
     */
    private String className;

    /**
     * 该班级的学生列表
     */
    private List<StudentWithStatusDTO> students;

    public Integer getGrade() {
        return grade;
    }

    public void setGrade(Integer grade) {
        this.grade = grade;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public List<StudentWithStatusDTO> getStudents() {
        return students;
    }

    public void setStudents(List<StudentWithStatusDTO> students) {
        this.students = students;
    }
}
