package com.daiwenhao.innovationcreditbackend.controller;

import com.daiwenhao.innovationcreditbackend.service.CacheService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/cache")
public class CacheController {

    @Resource
    private CacheService cacheService;

    @PostMapping("/refresh/activity")
    public void refreshActivityCache() {
        cacheService.refreshActivityCache();
    }

    @PostMapping("/refresh/credit-rule")
    public void refreshCreditRuleCache() {
        cacheService.refreshCreditRuleCache();
    }

    @PostMapping("/refresh/stats")
    public void refreshStatsCache() {
        cacheService.refreshStatsCache();
    }

    @DeleteMapping("/clear/{key}")
    public void clearCache(@PathVariable String key) {
        cacheService.clearCache(key);
    }

    @DeleteMapping("/clear-all")
    public void clearAllCache() {
        cacheService.clearAllCache();
    }
}
