package com.daiwenhao.innovationcreditbackend.service.impl;

import com.daiwenhao.innovationcreditbackend.dao.CollegeNoticeMapper;
import com.daiwenhao.innovationcreditbackend.dao.SchoolNoticeMapper;
import com.daiwenhao.innovationcreditbackend.entity.CollegeNotice;
import com.daiwenhao.innovationcreditbackend.entity.SchoolNotice;
import com.daiwenhao.innovationcreditbackend.service.StudentNoticeService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StudentNoticeServiceImpl implements StudentNoticeService {

    @Resource
    private SchoolNoticeMapper schoolNoticeMapper;

    @Resource
    private CollegeNoticeMapper collegeNoticeMapper;

    @Override
    public List<Map<String, Object>> getSchoolNotices(String studentId) {
        // 查询所有校级通知
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<SchoolNotice> wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        wrapper.orderByDesc("publish_time");
        List<SchoolNotice> notices = schoolNoticeMapper.selectList(wrapper);

        // 构建返回结果
        List<Map<String, Object>> result = new ArrayList<>();
        for (SchoolNotice notice : notices) {
            Map<String, Object> noticeMap = new HashMap<>();
            noticeMap.put("id", notice.getId());
            noticeMap.put("title", notice.getTitle());
            noticeMap.put("content", notice.getContent());
            noticeMap.put("publishTime", notice.getPublishTime());
            noticeMap.put("publisherName", notice.getPublisherName());
            noticeMap.put("status", notice.getStatus());
            result.add(noticeMap);
        }

        return result;
    }

    @Override
    public List<Map<String, Object>> getCollegeNotices(String studentId, Long collegeId) {
        // 查询学院通知
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<CollegeNotice> wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        wrapper.eq("college_id", collegeId);
        wrapper.orderByDesc("publish_time");
        List<CollegeNotice> notices = collegeNoticeMapper.selectList(wrapper);

        // 构建返回结果
        List<Map<String, Object>> result = new ArrayList<>();
        for (CollegeNotice notice : notices) {
            Map<String, Object> noticeMap = new HashMap<>();
            noticeMap.put("id", notice.getId());
            noticeMap.put("title", notice.getTitle());
            noticeMap.put("content", notice.getContent());
            noticeMap.put("publishTime", notice.getPublishTime());
            noticeMap.put("publisherName", notice.getPublisherName());
            noticeMap.put("status", notice.getStatus());
            result.add(noticeMap);
        }

        return result;
    }

    @Override
    public boolean markAsRead(String studentId, Long noticeId, String noticeType) {
        // 这里可以实现标记为已读的逻辑
        // 暂时返回true表示成功
        return true;
    }
}
