package com.daiwenhao.innovationcreditbackend.utils;

import com.daiwenhao.innovationcreditbackend.entity.User;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 当前用户工具类
 * 用于从SecurityContext中获取当前登录用户信息
 */
public class CurrentUserUtil {

    /**
     * 获取当前登录用户
     * @return 当前登录用户对象
     */
    public static User getCurrentUser() {
        try {
            var context = SecurityContextHolder.getContext();
            if (context == null) {
                return null;
            }
            var authentication = context.getAuthentication();
            if (authentication == null) {
                return null;
            }
            Object principal = authentication.getPrincipal();
            if (principal instanceof User) {
                return (User) principal;
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取当前登录用户名
     * @return 用户名
     */
    public static String getCurrentUsername() {
        User user = getCurrentUser();
        return user != null ? user.getUsername() : null;
    }

    /**
     * 获取当前登录用户角色
     * @return 角色
     */
    public static String getCurrentUserRole() {
        User user = getCurrentUser();
        return user != null ? user.getRole() : null;
    }

    /**
     * 获取当前登录用户所属学院ID
     * @return 学院ID
     */
    public static Long getCurrentUserCollegeId() {
        User user = getCurrentUser();
        return user != null ? user.getCollegeId() : null;
    }

    /**
     * 获取当前登录学生的学号
     * @return 学号
     */
    public static String getCurrentStudentId() {
        User user = getCurrentUser();
        return user != null ? user.getStudentId() : null;
    }

    /**
     * 获取当前登录用户姓名
     * @return 用户姓名
     */
    public static String getCurrentUserName() {
        User user = getCurrentUser();
        return user != null ? user.getName() : null;
    }
}