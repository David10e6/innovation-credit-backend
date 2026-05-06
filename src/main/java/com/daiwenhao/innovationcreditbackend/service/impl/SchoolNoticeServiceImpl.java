package com.daiwenhao.innovationcreditbackend.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.daiwenhao.innovationcreditbackend.dao.SchoolNoticeMapper;
import com.daiwenhao.innovationcreditbackend.entity.SchoolNotice;
import com.daiwenhao.innovationcreditbackend.service.SchoolNoticeService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Date;

@Service
public class SchoolNoticeServiceImpl implements SchoolNoticeService {

    @Resource
    private SchoolNoticeMapper schoolNoticeMapper;

    @Override
    public SchoolNotice publish(SchoolNotice notice, String publisher, String publisherName) {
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

        // 设置发布人信息
        notice.setPublisher(publisher);
        notice.setPublisherName(publisherName);
        notice.setStatus("published"); // 已发布
        
        // 如果未提供发布时间，使用当前时间
        if (notice.getPublishTime() == null) {
            notice.setPublishTime(new Date());
        }
        
        notice.setCreatedAt(new Date());
        notice.setUpdatedAt(new Date());

        // 保存数据
        schoolNoticeMapper.insert(notice);
        return notice;
    }

    @Override
    public SchoolNotice edit(Long id, SchoolNotice notice) {
        // 查找原通知
        SchoolNotice existingNotice = schoolNoticeMapper.selectById(id);
        if (existingNotice == null) {
            throw new IllegalArgumentException("通知不存在");
        }

        // 更新字段
        existingNotice.setTitle(notice.getTitle());
        existingNotice.setContent(notice.getContent());
        existingNotice.setEndTime(notice.getEndTime());
        existingNotice.setUpdatedAt(new Date());

        // 保存更新
        schoolNoticeMapper.updateById(existingNotice);
        return existingNotice;
    }

    @Override
    public boolean delete(Long id) {
        // 查找通知
        SchoolNotice notice = schoolNoticeMapper.selectById(id);
        if (notice == null) {
            return false;
        }

        // 删除通知
        schoolNoticeMapper.deleteById(id);
        return true;
    }

    @Override
    public Page<SchoolNotice> list(int page, int size, String title, Date startTime, Date endTime) {
        // 创建分页对象
        Page<SchoolNotice> pageInfo = new Page<>(page, size);

        // 构建查询条件
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<SchoolNotice> wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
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
        return schoolNoticeMapper.selectPage(pageInfo, wrapper);
    }

    @Override
    public SchoolNotice getById(Long id) {
        return schoolNoticeMapper.selectById(id);
    }
}