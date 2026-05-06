package com.daiwenhao.innovationcreditbackend.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.daiwenhao.innovationcreditbackend.entity.SchoolNotice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface SchoolNoticeMapper extends BaseMapper<SchoolNotice> {
    
    /**
     * 按标题和发布时间筛选查询校级通知
     * @param title 标题关键字
     * @param startTime 开始发布时间
     * @param endTime 结束发布时间
     * @return 通知列表
     */
    List<SchoolNotice> selectByTitleAndTime(@Param("title") String title, 
                                           @Param("startTime") Date startTime, 
                                           @Param("endTime") Date endTime);
    
    /**
     * 按状态查询校级通知
     * @param status 状态
     * @return 通知列表
     */
    List<SchoolNotice> selectByStatus(@Param("status") String status);
}