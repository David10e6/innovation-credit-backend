package com.daiwenhao.innovationcreditbackend.controller;

import com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO;
import com.daiwenhao.innovationcreditbackend.service.StudentNoticeService;
import com.daiwenhao.innovationcreditbackend.utils.CurrentUserUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * 学生通知控制器
 * 负责处理学生端通知相关的HTTP请求
 */
@RestController
@RequestMapping("/student/notice")
public class StudentNoticeController {

    @Resource
    private StudentNoticeService studentNoticeService;

    /**
     * 查询所有校级通知，按发布时间倒序
     * @return 响应结果
     */
    @GetMapping("/school")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseVO getSchoolNotices() {
        try {
            String studentId = CurrentUserUtil.getCurrentStudentId();
            if (studentId == null) {
                return ResponseVO.error("当前用户未关联学生信息");
            }
            return ResponseVO.success(studentNoticeService.getSchoolNotices(studentId));
        } catch (Exception e) {
            return ResponseVO.error(e.getMessage());
        }
    }

    /**
     * 查询当前学生所属学院的院级通知，按发布时间倒序
     * @return 响应结果
     */
    @GetMapping("/college")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseVO getCollegeNotices() {
        try {
            String studentId = CurrentUserUtil.getCurrentStudentId();
            Long collegeId = CurrentUserUtil.getCurrentUserCollegeId();
            if (studentId == null) {
                return ResponseVO.error("当前用户未关联学生信息");
            }
            if (collegeId == null) {
                return ResponseVO.error("当前学生未关联学院");
            }
            return ResponseVO.success(studentNoticeService.getCollegeNotices(studentId, collegeId));
        } catch (Exception e) {
            return ResponseVO.error(e.getMessage());
        }
    }

    /**
     * 标记通知为已读
     * @param id 通知ID
     * @param type 通知类型：school或college
     * @return 响应结果
     */
    @PutMapping("/read/{id}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseVO markAsRead(@PathVariable Long id, @RequestParam String type) {
        try {
            String studentId = CurrentUserUtil.getCurrentStudentId();
            if (studentId == null) {
                return ResponseVO.error("当前用户未关联学生信息");
            }
            if (!"school".equals(type) && !"college".equals(type)) {
                return ResponseVO.error("通知类型错误，只能是school或college");
            }
            boolean result = studentNoticeService.markAsRead(studentId, id, type);
            if (result) {
                return ResponseVO.success();
            } else {
                return ResponseVO.error("标记失败");
            }
        } catch (Exception e) {
            return ResponseVO.error(e.getMessage());
        }
    }
    
    /**
     * 根据学院ID获取学生通知列表
     * @param collegeId 学院ID
     * @return 通知列表
     */
    @GetMapping("/{collegeId}")
    public ResponseVO getStudentNoticesByCollegeId(@PathVariable Long collegeId) {
        try {
            String studentId = CurrentUserUtil.getCurrentStudentId();
            if (studentId == null) {
                return ResponseVO.error("当前用户未关联学生信息");
            }
            return ResponseVO.success(studentNoticeService.getCollegeNotices(studentId, collegeId));
        } catch (Exception e) {
            return ResponseVO.error(e.getMessage());
        }
    }
}