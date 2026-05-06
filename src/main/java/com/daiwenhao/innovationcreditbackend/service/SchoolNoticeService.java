package com.daiwenhao.innovationcreditbackend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.daiwenhao.innovationcreditbackend.entity.SchoolNotice;

import java.util.Date;
import java.util.List;

public interface SchoolNoticeService {
    
    /**
     * 发布校级通知
     * @param notice 通知信息
     * @param publisher 发布人账号
     * @param publisherName 发布人姓名
     * @return 发布的通知
     */
    SchoolNotice publish(SchoolNotice notice, String publisher, String publisherName);
    
    /**
     * 编辑校级通知
     * @param id 通知ID
     * @param notice 通知信息
     * @return 编辑后的通知
     */
    SchoolNotice edit(Long id, SchoolNotice notice);
    
    /**
     * 删除校级通知
     * @param id 通知ID
     * @return 是否删除成功
     */
    boolean delete(Long id);
    
    /**
     * 分页查询校级通知列表
     * @param page 页码
     * @param size 每页大小
     * @param title 标题关键字
     * @param startTime 开始发布时间
     * @param endTime 结束发布时间
     * @return 分页结果
     */
    Page<SchoolNotice> list(int page, int size, String title, Date startTime, Date endTime);
    
    /**
     * 根据ID查询校级通知
     * @param id 通知ID
     * @return 通知信息
     */
    SchoolNotice getById(Long id);
}