package com.daiwenhao.innovationcreditbackend.controller;

import com.daiwenhao.innovationcreditbackend.entity.User;
import com.daiwenhao.innovationcreditbackend.entity.dto.CollegeCreditStatsDTO;
import com.daiwenhao.innovationcreditbackend.entity.dto.CreditRecordDTO;
import com.daiwenhao.innovationcreditbackend.entity.dto.SchoolCreditStatsDTO;
import com.daiwenhao.innovationcreditbackend.entity.dto.StudentCreditStatsDTO;
import com.daiwenhao.innovationcreditbackend.service.CreditStatsService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 学分统计控制器
 * 负责处理学分统计相关的HTTP请求，包括学生学分统计、学院学分统计、学校学分统计等操作
 */
@RestController
@RequestMapping({"/credit-stats", "/credit"})
public class CreditStatsController {

    @Resource
    private CreditStatsService creditStatsService;

    /**
     * 获取学生的学分记录列表
     * @param studentId 学生ID
     * @return 学生学分记录列表
     */
    @GetMapping("/student/{studentId}")
    public com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO getStudentCreditRecords(@PathVariable String studentId) {
        StudentCreditStatsDTO stats = creditStatsService.getStudentCreditStats(studentId);
        return com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO.success(stats);
    }

    /**
     * 获取学院的学分统计数据
     * @param collegeId 学院ID
     * @return 学院学分统计数据
     */
    @GetMapping("/college/{collegeId}")
    public CollegeCreditStatsDTO getCollegeStats(@PathVariable Long collegeId) {
        return creditStatsService.getCollegeCreditStats(collegeId);
    }

    /**
     * 获取学校的学分统计数据
     * @return 学校学分统计数据
     */
    @GetMapping("/school")
    public SchoolCreditStatsDTO getSchoolStats() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            throw new RuntimeException("未授权访问");
        }
        
        User user = (User) principal;
        // 只有学校管理员可以访问学校级别的统计数据
        if (!"school".equals(user.getRole())) {
            throw new RuntimeException("无权访问学校统计数据");
        }
        
        return creditStatsService.getSchoolCreditStats();
    }

    /**
     * 刷新学分统计缓存
     */
    @PostMapping("/refresh")
    public void refreshCache() {
        creditStatsService.refreshStatsCache();
    }

    /**
     * 同步单个学生的学分数据
     * @param studentId 学生ID
     * @return 是否同步成功
     */
    @GetMapping("/sync/{studentId}")
    public boolean syncStudentCredit(@PathVariable String studentId) {
        return creditStatsService.syncStudentCredit(studentId);
    }
    
    /**
     * 同步单个学生的学分数据（POST方式，兼容前端需求）
     * @param studentId 学生ID
     * @return 同步结果
     */
    @PostMapping("/sync/{studentId}")
    public com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO syncStudentCreditPost(@PathVariable String studentId) {
        boolean result = creditStatsService.syncStudentCredit(studentId);
        return com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO.success(result);
    }

    /**
     * 批量同步所有学生的学分数据
     * @return 同步成功的学生数量
     */
    @GetMapping("/sync/all")
    public int syncAllStudentsCredit() {
        return creditStatsService.syncAllStudentsCredit();
    }

    @GetMapping("/all-colleges-pass-rate")
    public com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO getAllCollegesPassRate(@RequestParam(required = false) String grade) {
        return com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO.success(creditStatsService.getAllCollegesPassRate(grade));
    }


}
