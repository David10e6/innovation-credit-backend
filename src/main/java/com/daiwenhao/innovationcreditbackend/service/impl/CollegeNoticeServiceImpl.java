package com.daiwenhao.innovationcreditbackend.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.daiwenhao.innovationcreditbackend.dao.CollegeNoticeMapper;
import com.daiwenhao.innovationcreditbackend.entity.CollegeNotice;
import com.daiwenhao.innovationcreditbackend.service.CollegeNoticeService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Date;

@Service
public class CollegeNoticeServiceImpl implements CollegeNoticeService {

    @Resource
    private CollegeNoticeMapper collegeNoticeMapper;

    @Override
    public CollegeNotice publish(CollegeNotice notice, String publisher, String publisherName, Long collegeId) {
        // 校验必填字段
        if (notice.getTitle() == null || notice.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("通知标题不能为空");
        }
        if (notice.getContent() == null || notice.getContent().trim().isEmpty()) {
            throw new IllegalArgumentException("通知内容不能为空");
        }
        if (notice.getEndTime() == null) {
            throw new IllegalArgumentException("通知过期时间不能为空");
        }

        // 设置发布人信息和学院信息
        notice.setPublisher(publisher);
        notice.setPublisherName(publisherName);
        notice.setCollegeId(collegeId);
        notice.setStatus("published"); // 已发布
        
        // 如果未提供发布时间，使用当前时间
        if (notice.getPublishTime() == null) {
            notice.setPublishTime(new Date());
        }
        
        notice.setCreatedAt(new Date());
        notice.setUpdatedAt(new Date());

        // 保存数据
        collegeNoticeMapper.insert(notice);
        return notice;
    }

    @Override
    public CollegeNotice edit(Long id, CollegeNotice notice, Long collegeId) {
        // 查找原通知
        CollegeNotice existingNotice = collegeNoticeMapper.selectById(id);
        if (existingNotice == null) {
            throw new IllegalArgumentException("通知不存在");
        }

        // 校验学院权限
        if (!existingNotice.getCollegeId().equals(collegeId)) {
            throw new IllegalArgumentException("无权操作其他学院的通知");
        }

        // 更新字段
        existingNotice.setTitle(notice.getTitle());
        existingNotice.setContent(notice.getContent());
        existingNotice.setEndTime(notice.getEndTime());
        existingNotice.setUpdatedAt(new Date());

        // 保存更新
        collegeNoticeMapper.updateById(existingNotice);
        return existingNotice;
    }

    @Override
    public boolean delete(Long id, Long collegeId) {
        // 查找通知
        CollegeNotice notice = collegeNoticeMapper.selectById(id);
        if (notice == null) {
            return false;
        }

        // 校验学院权限
        if (!notice.getCollegeId().equals(collegeId)) {
            throw new IllegalArgumentException("无权操作其他学院的通知");
        }

        // 删除通知
        collegeNoticeMapper.deleteById(id);
        return true;
    }

    @Override
    public Page<CollegeNotice> list(int page, int size, Long collegeId, String title, Date startTime, Date endTime) {
        // 创建分页对象
        Page<CollegeNotice> pageInfo = new Page<>(page, size);

        // 构建查询条件
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<CollegeNotice> wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        // 强制拼接学院条件，确保数据隔离
        wrapper.eq("college_id", collegeId);
        if (title != null && !title.trim().isEmpty()) {
            wrapper.like("title", title);
        }
        if (startTime != null) {
            wrapper.ge("publish_time", startTime);
        }
        if (endTime != null) {
            wrapper.le("publish_time", endTime);
        }
        wrapper.orderByDesc("publish_time");

        // 执行分页查询
        return collegeNoticeMapper.selectPage(pageInfo, wrapper);
    }

    @Override
    public CollegeNotice getById(Long id, Long collegeId) {
        // 查找通知
        CollegeNotice notice = collegeNoticeMapper.selectById(id);
        if (notice == null) {
            return null;
        }

        // 校验学院权限
        if (!notice.getCollegeId().equals(collegeId)) {
            throw new IllegalArgumentException("无权查看其他学院的通知");
        }

        return notice;
    }
}