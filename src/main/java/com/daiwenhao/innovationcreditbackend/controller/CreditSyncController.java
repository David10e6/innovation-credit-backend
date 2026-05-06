package com.daiwenhao.innovationcreditbackend.controller;

import com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO;
import com.daiwenhao.innovationcreditbackend.service.CreditStatsService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * 学分同步控制器
 * 负责处理学分同步相关的HTTP请求，包括单个学生学分同步和批量更新所有学生学分
 */
@RestController
@RequestMapping({"/credit-sync", "/api/credit-sync"})
public class CreditSyncController {

    @Resource
    private CreditStatsService creditStatsService;

    /**
     * 同步单个学生的学分数据
     * @param studentId 学生ID
     * @return 同步结果
     */
    @PostMapping("/student/{studentId}")
    public ResponseVO syncStudentCredit(@PathVariable String studentId) {
        boolean result = creditStatsService.syncStudentCredit(studentId);
        return ResponseVO.success(result);
    }

    /**
     * 批量同步所有学生的学分数据
     * @return 同步结果，包含成功同步的学生数量
     */
    @PostMapping("/all")
    public ResponseVO syncAllStudentsCredit() {
        int successCount = creditStatsService.syncAllStudentsCredit();
        return ResponseVO.success(successCount);
    }
}
