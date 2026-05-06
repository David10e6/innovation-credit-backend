package com.daiwenhao.innovationcreditbackend.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.daiwenhao.innovationcreditbackend.entity.ActivityParticipant;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ActivityParticipantMapper extends BaseMapper<ActivityParticipant> {

    List<ActivityParticipant> selectByActivityId(Long activityId);
    List<ActivityParticipant> selectByStudentId(String studentId);
}
