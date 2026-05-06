package com.daiwenhao.innovationcreditbackend.service.impl;

import com.daiwenhao.innovationcreditbackend.service.ActivityService;
import com.daiwenhao.innovationcreditbackend.service.CacheService;
import com.daiwenhao.innovationcreditbackend.service.CreditRuleService;
import com.daiwenhao.innovationcreditbackend.service.CreditStatsService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Set;

@Service
public class CacheServiceImpl implements CacheService {

    @Resource
    private ActivityService activityService;

    @Resource
    private CreditRuleService creditRuleService;

    @Resource
    private CreditStatsService creditStatsService;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public void refreshActivityCache() {
        activityService.refreshActivityCache();
    }

    @Override
    public void refreshCreditRuleCache() {
        creditRuleService.refreshCache();
    }

    @Override
    public void refreshStatsCache() {
        creditStatsService.refreshStatsCache();
    }

    @Override
    public void clearCache(String key) {
        redisTemplate.delete(key);
    }

    @Override
    public void clearAllCache() {
        Set<String> keys = redisTemplate.keys("*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}
