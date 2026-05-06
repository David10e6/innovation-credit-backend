package com.daiwenhao.innovationcreditbackend.controller;

import com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 根路径控制器
 * 处理根路径的请求，返回服务状态信息
 */
@RestController
@RequestMapping("/")
public class RootController {

    /**
     * 处理根路径请求
     * @return 服务状态信息
     */
    @GetMapping
    public ResponseVO root() {
        return ResponseVO.success("创新学分管理系统后端服务正在运行");
    }
}
