package com.daiwenhao.innovationcreditbackend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.daiwenhao.innovationcreditbackend.dao.MajorMapper;
import com.daiwenhao.innovationcreditbackend.entity.Major;
import com.daiwenhao.innovationcreditbackend.service.MajorService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 专业服务实现类
 */
@Service
public class MajorServiceImpl extends ServiceImpl<MajorMapper, Major> implements MajorService {

    @Override
    public List<Major> getByCollegeId(Long collegeId) {
        return baseMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Major>().eq("college_id", collegeId));
    }
}
