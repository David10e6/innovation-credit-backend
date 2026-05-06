package com.daiwenhao.innovationcreditbackend.controller;

import com.daiwenhao.innovationcreditbackend.entity.User;
import com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO;
import com.daiwenhao.innovationcreditbackend.service.UserService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 认证管理控制器
 * 负责处理用户认证相关的HTTP请求，包括登录、注册、获取用户信息、更新用户信息等操作
 */
@RestController
@RequestMapping("/auth")
public class UserController {

    @Resource
    private UserService userService;

    /**
     * 用户登录
     * @param credentials 包含用户名、密码和角色的凭证
     * @return 响应结果，包含登录状态、用户信息和JWT token
     */
    @PostMapping("/login")
    public ResponseVO login(@RequestBody Map<String, Object> credentials) {
        String username = (String) credentials.get("username");
        String password = (String) credentials.get("password");
        Object roleObj = credentials.get("role");
        Integer role = null;
        if (roleObj != null) {
            if (roleObj instanceof Integer) {
                role = (Integer) roleObj;
            } else if (roleObj instanceof String) {
                try {
                    role = Integer.parseInt((String) roleObj);
                } catch (NumberFormatException e) {
                    // 忽略转换错误，继续登录
                }
            }
        }
        Map<String, Object> result = userService.login(username, password, role);
        if (result == null) {
            return ResponseVO.error("用户名或密码错误");
        }
        return ResponseVO.success(result);
    }

    /**
     * 用户注册
     * @param user 用户对象
     * @return 响应结果，包含注册状态
     */
    @PostMapping("/register")
    public ResponseVO register(@RequestBody User user) {
        boolean result = userService.register(user);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("注册失败，用户名已存在");
        }
    }

    /**
     * 根据ID获取用户信息
     * @param id 用户ID
     * @return 响应结果，包含用户信息
     */
    @GetMapping("/user/{id}")
    public ResponseVO getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return ResponseVO.error("用户不存在");
        }
        return ResponseVO.success(user);
    }

    /**
     * 更新用户信息
     * @param user 用户对象
     * @return 响应结果，包含更新状态
     */
    @PutMapping("/user")
    public ResponseVO updateUser(@RequestBody User user) {
        boolean result = userService.updateById(user);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("更新失败");
        }
    }


}
