package com.daiwenhao.innovationcreditbackend.entity.dto;

import com.daiwenhao.innovationcreditbackend.entity.vo.StudentVO;

/**
 * 带有学分完成情况的学生DTO
 * 用于向前端传递学生信息和学分完成情况
 */
public class StudentWithStatusDTO extends StudentVO {

    /**
     * 学分完成情况
     * 完成/未完成
     */
    private String creditStatus;

    public String getCreditStatus() {
        return creditStatus;
    }

    public void setCreditStatus(String creditStatus) {
        this.creditStatus = creditStatus;
    }
}
