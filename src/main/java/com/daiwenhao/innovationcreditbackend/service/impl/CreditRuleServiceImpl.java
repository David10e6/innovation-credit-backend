package com.daiwenhao.innovationcreditbackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.daiwenhao.innovationcreditbackend.dao.CreditRuleMapper;
import com.daiwenhao.innovationcreditbackend.entity.CreditRule;
import com.daiwenhao.innovationcreditbackend.service.CreditRuleService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.io.Serializable;
import java.util.List;

@Service
public class CreditRuleServiceImpl extends ServiceImpl<CreditRuleMapper, CreditRule> implements CreditRuleService {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    private static final String CREDIT_RULE_KEY = "credit:rule:all";

    @Override
    public void refreshCache() {
        List<CreditRule> rules = baseMapper.selectList(null);
        redisTemplate.opsForValue().set(CREDIT_RULE_KEY, rules);
    }

    @Override
    public CreditRule getCreditRule(String activityType, String level, String rankName) {
        QueryWrapper<CreditRule> wrapper = new QueryWrapper<>();
        wrapper.eq("activity_type", activityType);
        wrapper.eq("level", level);
        wrapper.eq("rank_name", rankName);
        wrapper.eq("status", 1); // 只获取有效的规则
        return baseMapper.selectOne(wrapper);
    }

    @Override
    public List<CreditRule> getAllValidRules() {
        QueryWrapper<CreditRule> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1); // 只获取有效的规则
        return baseMapper.selectList(wrapper);
    }

    @Override
    public boolean save(CreditRule entity) {
        boolean result = super.save(entity);
        if (result) {
            refreshCache();
        }
        return result;
    }

    @Override
    public boolean updateById(CreditRule entity) {
        boolean result = super.updateById(entity);
        if (result) {
            refreshCache();
        }
        return result;
    }

    @Override
    public boolean removeById(Serializable id) {
        boolean result = super.removeById(id);
        if (result) {
            refreshCache();
        }
        return result;
    }
}
