package com.daiwenhao.innovationcreditbackend.controller;

import com.daiwenhao.innovationcreditbackend.entity.User;
import com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO;
import com.daiwenhao.innovationcreditbackend.service.CreditStatsService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/counselor")
public class CounselorStatsController {

    @Resource
    private CreditStatsService creditStatsService;

    @GetMapping("/stats/overview/{collegeId}")
    public ResponseVO getCounselorStatsOverview(@PathVariable Long collegeId) {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof User) {
                User user = (User) principal;
                if ("college".equals(user.getRole()) && !user.getCollegeId().equals(collegeId)) {
                    return ResponseVO.forbidden("无权访问其他学院统计信息");
                }
            }
            return ResponseVO.success(creditStatsService.getCounselorStatsOverview(collegeId));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.serverError("服务器内部错误: " + e.getMessage());
        }
    }

    @GetMapping("/stats/class-credit/{collegeId}")
    public ResponseVO getClassCreditStats(@PathVariable Long collegeId) {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof User) {
                User user = (User) principal;
                if ("college".equals(user.getRole()) && !user.getCollegeId().equals(collegeId)) {
                    return ResponseVO.forbidden("无权访问其他学院统计信息");
                }
            }
            return ResponseVO.success(creditStatsService.getClassCreditStats(collegeId));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.serverError("服务器内部错误: " + e.getMessage());
        }
    }

    @GetMapping("/stats/audit-trend/{collegeId}")
    public ResponseVO getAuditTrend(@PathVariable Long collegeId) {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof User) {
                User user = (User) principal;
                if ("college".equals(user.getRole()) && !user.getCollegeId().equals(collegeId)) {
                    return ResponseVO.forbidden("无权访问其他学院统计信息");
                }
            }
            return ResponseVO.success(creditStatsService.getAuditTrend(collegeId));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.serverError("服务器内部错误: " + e.getMessage());
        }
    }

    @GetMapping("/students/{collegeId}")
    public ResponseVO getStudents(@PathVariable Long collegeId,
                                  @RequestParam(required = false) String grade,
                                  @RequestParam(required = false) String className,
                                  @RequestParam(required = false) String status) {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof User) {
                User user = (User) principal;
                if ("college".equals(user.getRole()) && !user.getCollegeId().equals(collegeId)) {
                    return ResponseVO.forbidden("无权访问其他学院学生信息");
                }
            }
            return ResponseVO.success(creditStatsService.getStudentCreditList(collegeId, grade, className, status));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.serverError("服务器内部错误: " + e.getMessage());
        }
    }
}