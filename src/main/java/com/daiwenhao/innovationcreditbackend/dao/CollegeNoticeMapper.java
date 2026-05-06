package com.daiwenhao.innovationcreditbackend.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.daiwenhao.innovationcreditbackend.entity.CollegeNotice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface CollegeNoticeMapper extends BaseMapper<CollegeNotice> {
    
    /**
     * 按学院、标题和发布时间筛选查询院级通知
     * @param collegeId 学院ID
     * @param title 标题关键字
     * @param startTime 开始发布时间
     * @param endTime 结束发布时间
     * @return 通知列表
     */
    List<CollegeNotice> selectByCollegeAndTitleAndTime(@Param("collegeId") Long collegeId, 
                                                     @Param("title") String title, 
                                                     @Param("startTime") Date startTime, 
                                                     @Param("endTime") Date endTime);
    
    /**
     * 按学院和状态查询院级通知
     * @param collegeId 学院ID
     * @param status 状态
     * @return 通知列表
     */
    List<CollegeNotice> selectByCollegeAndStatus(@Param("collegeId") Long collegeId, @Param("status") String status);
}