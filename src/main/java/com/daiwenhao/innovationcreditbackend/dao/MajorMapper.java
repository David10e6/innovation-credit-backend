package com.daiwenhao.innovationcreditbackend.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.daiwenhao.innovationcreditbackend.entity.Major;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MajorMapper extends BaseMapper<Major> {

    List<Major> selectByCollegeId(Long collegeId);
}
