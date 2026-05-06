package com.daiwenhao.innovationcreditbackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.daiwenhao.innovationcreditbackend.entity.User;

import java.util.Map;

/**
 * 用户服务接口
 * 定义用户相关的业务逻辑方法，包括登录、注册、获取用户信息等操作
 */
public interface UserService extends IService<User> {

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 包含用户信息和JWT token的Map，登录失败返回null
     */
    Map<String, Object> login(String username, String password);
    
    /**
     * 用户登录（带角色参数）
     * @param username 用户名
     * @param password 密码
     * @param role 角色（1: 学生, 2: 辅导员, 3: 管理员）
     * @return 包含用户信息和JWT token的Map，登录失败返回null
     */
    Map<String, Object> login(String username, String password, Integer role);
    
    /**
     * 用户注册
     * @param user 用户对象
     * @return 注册是否成功
     */
    boolean register(User user);
    
    /**
     * 根据用户名获取用户信息
     * @param username 用户名
     * @return 用户对象
     */
    User getByUsername(String username);
    
    /**
     * 根据学生ID获取用户信息
     * @param studentId 学生ID
     * @return 用户对象
     */
    User getByStudentId(String studentId);
}
