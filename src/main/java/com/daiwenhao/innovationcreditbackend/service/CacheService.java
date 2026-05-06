package com.daiwenhao.innovationcreditbackend.service;

public interface CacheService {

    void refreshActivityCache();
    void refreshCreditRuleCache();
    void refreshStatsCache();
    void clearCache(String key);
    void clearAllCache();
}
