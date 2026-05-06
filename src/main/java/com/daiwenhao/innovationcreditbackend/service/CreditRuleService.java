package com.daiwenhao.innovationcreditbackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.daiwenhao.innovationcreditbackend.entity.CreditRule;

import java.util.List;

public interface CreditRuleService extends IService<CreditRule> {

    void refreshCache();
    
    /**
     * 根据活动类型、级别和获奖名次获取对应的学分规则
     * @param activityType 活动类型
     * @param level 活动级别
     * @param rankName 获奖名次
     * @return 学分规则
     */
    CreditRule getCreditRule(String activityType, String level, String rankName);
    
    /**
     * 获取所有有效的学分规则
     * @return 学分规则列表
     */
    List<CreditRule> getAllValidRules();
}
