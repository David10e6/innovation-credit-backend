package com.daiwenhao.innovationcreditbackend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.daiwenhao.innovationcreditbackend.entity.CreditRule;
import com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO;
import com.daiwenhao.innovationcreditbackend.service.CreditRuleService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping({"/credit-rule", "/api/credit-rule"})
public class CreditRuleController {

    @Resource
    private CreditRuleService creditRuleService;

    @PostMapping
    public ResponseVO save(@RequestBody CreditRule creditRule) {
        boolean result = creditRuleService.save(creditRule);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("保存失败");
        }
    }

    @PutMapping
    public ResponseVO update(@RequestBody CreditRule creditRule) {
        boolean result = creditRuleService.updateById(creditRule);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("更新失败");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseVO delete(@PathVariable Long id) {
        boolean result = creditRuleService.removeById(id);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("删除失败");
        }
    }

    @GetMapping("/{id}")
    public ResponseVO getById(@PathVariable Long id) {
        CreditRule creditRule = creditRuleService.getById(id);
        if (creditRule == null) {
            return ResponseVO.error("学分规则不存在");
        }
        return ResponseVO.success(creditRule);
    }

    @GetMapping("/page")
    public ResponseVO getPage(@RequestParam Integer current, @RequestParam Integer size) {
        IPage<CreditRule> page = creditRuleService.page(new Page<>(current, size));
        return ResponseVO.success(page);
    }

    @GetMapping("/list")
    public ResponseVO list() {
        List<CreditRule> creditRules = creditRuleService.list();
        return ResponseVO.success(creditRules);
    }

    @PostMapping("/refresh")
    public ResponseVO refreshCache() {
        creditRuleService.refreshCache();
        return ResponseVO.success();
    }

    /**
     * 根据活动类型、级别和角色/名次计算学分
     * @param activityType 活动类型
     * @param level 级别
     * @param role 个人角色/名次
     * @return 学分信息
     */
    @GetMapping("/calculate")
    public ResponseVO calculateCredit(@RequestParam String activityType, 
                                      @RequestParam String level, 
                                      @RequestParam String role) {
        CreditRule creditRule = creditRuleService.getCreditRule(activityType, level, role);
        
        if (creditRule == null) {
            return ResponseVO.error("未找到匹配的学分规则");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("credit", creditRule.getCredit());
        
        return ResponseVO.success(result);
    }

    /**
     * 获取活动类型、级别和学分规则列表
     * @return 活动类型、级别和学分规则列表
     */
    @GetMapping("/activity-types")
    public ResponseVO getActivityTypes() {
        List<CreditRule> rules = creditRuleService.getAllValidRules();
        
        // 提取活动类型
        Set<String> activityTypes = rules.stream()
                .map(CreditRule::getActivityType)
                .collect(Collectors.toSet());
        
        // 提取活动级别
        Set<String> levels = rules.stream()
                .map(CreditRule::getLevel)
                .collect(Collectors.toSet());
        
        // 转换学分规则为所需格式
        List<Map<String, Object>> creditRules = rules.stream().map(rule -> {
            Map<String, Object> ruleMap = new HashMap<>();
            ruleMap.put("activityType", rule.getActivityType());
            ruleMap.put("level", rule.getLevel());
            ruleMap.put("role", rule.getRankName());
            ruleMap.put("credit", rule.getCredit());
            return ruleMap;
        }).collect(Collectors.toList());
        
        // 构建响应
        Map<String, Object> result = new HashMap<>();
        result.put("activityTypes", activityTypes);
        result.put("levels", levels);
        result.put("creditRules", creditRules);
        
        return ResponseVO.success(result);
    }
}
