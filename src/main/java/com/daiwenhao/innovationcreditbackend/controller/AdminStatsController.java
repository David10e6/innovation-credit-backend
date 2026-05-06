package com.daiwenhao.innovationcreditbackend.controller;

import com.daiwenhao.innovationcreditbackend.entity.User;
import com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO;
import com.daiwenhao.innovationcreditbackend.service.CreditStatsService;
import com.daiwenhao.innovationcreditbackend.service.StudentService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/admin")
public class AdminStatsController {

    @Resource
    private CreditStatsService creditStatsService;

    @Resource
    private StudentService studentService;

    @GetMapping("/stats/overview")
    public ResponseVO getAdminStatsOverview() {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof User) {
                User user = (User) principal;
                if (!"school".equals(user.getRole()) && !"admin".equals(user.getRole())) {
                    return ResponseVO.forbidden("无权访问管理员统计接口");
                }
            }
            return ResponseVO.success(creditStatsService.getAdminStatsOverview());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.serverError("服务器内部错误: " + e.getMessage());
        }
    }

    @GetMapping("/major/credit-ranking")
    public ResponseVO getMajorCreditRanking(@RequestParam(required = false) String grade, @RequestParam(required = false) String major) {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof User) {
                User user = (User) principal;
                if (!"school".equals(user.getRole()) && !"admin".equals(user.getRole())) {
                    return ResponseVO.forbidden("无权访问管理员统计接口");
                }
            }
            return ResponseVO.success(creditStatsService.getMajorCreditRanking(grade, major));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.serverError("服务器内部错误: " + e.getMessage());
        }
    }

    @GetMapping("/grade/list")
    public ResponseVO getGradeList() {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof User) {
                User user = (User) principal;
                if (!"school".equals(user.getRole()) && !"admin".equals(user.getRole())) {
                    return ResponseVO.forbidden("无权访问管理员统计接口");
                }
            }
            return ResponseVO.success(studentService.getAllGrades());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.serverError("服务器内部错误: " + e.getMessage());
        }
    }
}
