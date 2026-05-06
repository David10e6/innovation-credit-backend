package com.daiwenhao.innovationcreditbackend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.daiwenhao.innovationcreditbackend.entity.CollegeNotice;

import java.util.Date;

public interface CollegeNoticeService {
    
    /**
     * 发布院级通知
     * @param notice 通知信息
     * @param publisher 发布人账号
     * @param publisherName 发布人姓名
     * @param collegeId 所属学院ID
     * @return 发布的通知
     */
    CollegeNotice publish(CollegeNotice notice, String publisher, String publisherName, Long collegeId);
    
    /**
     * 编辑院级通知
     * @param id 通知ID
     * @param notice 通知信息
     * @param collegeId 操作人所属学院ID
     * @return 编辑后的通知
     */
    CollegeNotice edit(Long id, CollegeNotice notice, Long collegeId);
    
    /**
     * 删除院级通知
     * @param id 通知ID
     * @param collegeId 操作人所属学院ID
     * @return 是否删除成功
     */
    boolean delete(Long id, Long collegeId);
    
    /**
     * 分页查询本院通知列表
     * @param page 页码
     * @param size 每页大小
     * @param collegeId 学院ID
     * @param title 标题关键字
     * @param startTime 开始发布时间
     * @param endTime 结束发布时间
     * @return 分页结果
     */
    Page<CollegeNotice> list(int page, int size, Long collegeId, String title, Date startTime, Date endTime);
    
    /**
     * 根据ID查询院级通知
     * @param id 通知ID
     * @param collegeId 学院ID
     * @return 通知信息
     */
    CollegeNotice getById(Long id, Long collegeId);
}