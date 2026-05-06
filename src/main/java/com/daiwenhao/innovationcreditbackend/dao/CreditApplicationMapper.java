package com.daiwenhao.innovationcreditbackend.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.daiwenhao.innovationcreditbackend.entity.CreditApplication;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CreditApplicationMapper extends BaseMapper<CreditApplication> {

    List<CreditApplication> selectByStudentId(String studentId);
    List<CreditApplication> selectByCollegeId(Long collegeId);
    List<CreditApplication> selectByAuditStatus(Integer auditStatus);
    List<CreditApplication> selectByAuditLevel(Integer auditLevel);
}
