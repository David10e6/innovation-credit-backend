package com.daiwenhao.innovationcreditbackend.service;

import com.daiwenhao.innovationcreditbackend.entity.CollegeNotice;
import com.daiwenhao.innovationcreditbackend.entity.SchoolNotice;

import java.util.List;
import java.util.Map;

public interface StudentNoticeService {
    
    /**
     * 查询所有校级通知，按发布时间倒序
     * @param studentId 学生学号
     * @return 通知列表，包含已读状态
     */
    List<Map<String, Object>> getSchoolNotices(String studentId);
    
    /**
     * 查询当前学生所属学院的院级通知，按发布时间倒序
     * @param studentId 学生学号
     * @param collegeId 学生所属学院ID
     * @return 通知列表，包含已读状态
     */
    List<Map<String, Object>> getCollegeNotices(String studentId, Long collegeId);
    
    /**
     * 标记通知为已读
     * @param studentId 学生学号
     * @param noticeId 通知ID
     * @param noticeType 通知类型：school或college
     * @return 是否标记成功
     */
    boolean markAsRead(String studentId, Long noticeId, String noticeType);
}