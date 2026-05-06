package com.daiwenhao.innovationcreditbackend.utils;

import com.daiwenhao.innovationcreditbackend.exception.ValidationException;

public class ValidationUtils {

    public static void validateStudentId(String studentId) {
        if (studentId == null || studentId.isEmpty()) {
            throw new ValidationException("学号不能为空");
        }
        if (studentId.length() < 8 || studentId.length() > 12) {
            throw new ValidationException("学号长度应在8-12位之间");
        }
    }

    public static void validateCredit(Double credit) {
        if (credit == null || credit <= 0) {
            throw new ValidationException("学分必须大于0");
        }
        if (credit > 10) {
            throw new ValidationException("学分不能超过10分");
        }
    }

    public static void validateActivityTime(java.util.Date startTime, java.util.Date endTime) {
        if (startTime == null || endTime == null) {
            throw new ValidationException("活动时间不能为空");
        }
        if (startTime.after(endTime)) {
            throw new ValidationException("开始时间不能晚于结束时间");
        }
    }

    public static void validateRequired(String fieldName, Object value) {
        if (value == null) {
            throw new ValidationException(fieldName + "不能为空");
        }
        if (value instanceof String && ((String) value).isEmpty()) {
            throw new ValidationException(fieldName + "不能为空");
        }
    }
}
