package com.daiwenhao.innovationcreditbackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.daiwenhao.innovationcreditbackend.entity.Major;

import java.util.List;

/**
 * 专业服务接口
 */
public interface MajorService extends IService<Major> {

    /**
     * 根据学院ID获取专业列表
     * @param collegeId 学院ID
     * @return 专业列表
     */
    List<Major> getByCollegeId(Long collegeId);
}
