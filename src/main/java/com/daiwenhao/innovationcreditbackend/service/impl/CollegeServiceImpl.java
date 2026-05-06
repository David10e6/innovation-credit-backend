package com.daiwenhao.innovationcreditbackend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.daiwenhao.innovationcreditbackend.dao.CollegeMapper;
import com.daiwenhao.innovationcreditbackend.entity.College;
import com.daiwenhao.innovationcreditbackend.service.CollegeService;
import org.springframework.stereotype.Service;

@Service
public class CollegeServiceImpl extends ServiceImpl<CollegeMapper, College> implements CollegeService {
}
