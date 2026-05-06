package com.daiwenhao.innovationcreditbackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.daiwenhao.innovationcreditbackend.dao.UserDao;
import com.daiwenhao.innovationcreditbackend.entity.User;
import com.daiwenhao.innovationcreditbackend.service.CollegeService;
import com.daiwenhao.innovationcreditbackend.service.UserService;
import com.daiwenhao.innovationcreditbackend.utils.JwtUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务实现类
 * 负责处理用户相关的业务逻辑，包括登录、注册、获取用户信息等操作
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserDao, User> implements UserService {

    @Resource
    private PasswordEncoder passwordEncoder;

    @Resource
    private JwtUtils jwtUtils;

    @Resource
    private CollegeService collegeService;

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 包含用户信息和JWT token的Map，登录失败返回null
     */
    @Override
    public Map<String, Object> login(String username, String password) {
        return login(username, password, null);
    }
    
    /**
     * 用户登录（带角色参数）
     * @param username 用户名
     * @param password 密码
     * @param role 角色（1: 学生, 2: 辅导员, 3: 管理员）
     * @return 包含用户信息和JWT token的Map，登录失败返回null
     */
    @Override
    public Map<String, Object> login(String username, String password, Integer role) {
        // 查找用户
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        // 如果提供了role参数，进行角色验证
        if (role != null) {
            String roleStr = convertRole(role);
            if (roleStr != null) {
                wrapper.eq("role", roleStr);
            }
        }
        User user = baseMapper.selectOne(wrapper);

        if (user == null) {
            return null;
        }

        // 密码验证逻辑：兼容明文密码、BCrypt加密密码和MD5加密密码
        String dbPassword = user.getPassword();
        boolean passwordMatch = false;

        if (dbPassword == null) {
            return null;
        }

        // 检查是否为BCrypt加密串（以$2a$/2b$/2y$开头）
        if (dbPassword.startsWith("$2a$") || dbPassword.startsWith("$2b$") || dbPassword.startsWith("$2y$")) {
            passwordMatch = passwordEncoder.matches(password, dbPassword);
        }
        // 检查是否为MD5加密串（32位十六进制）
        else if (dbPassword.matches("^[0-9a-fA-F]{32}$")) {
            passwordMatch = dbPassword.equals(md5Encrypt(password));
        }
        // 否则视为明文密码
        else {
            passwordMatch = password.equals(dbPassword);
        }

        if (!passwordMatch) {
            return null;
        }

        // 生成JWT令牌
        String token = jwtUtils.generateToken(username);

        // 构建用户信息Map，添加collegeName字段
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("name", user.getName());
        userInfo.put("role", user.getRole());
        userInfo.put("collegeId", user.getCollegeId());
        userInfo.put("studentId", user.getStudentId());
        
        // 如果用户有collegeId，添加collegeName字段
        if (user.getCollegeId() != null) {
            String collegeName = collegeService.getById(user.getCollegeId()).getName();
            userInfo.put("collegeName", collegeName);
        }

        // 返回用户信息和令牌
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", userInfo);
        return result;
    }
    
    /**
     * 将数字角色转换为字符串角色
     * @param role 数字角色（1: 学生, 2: 辅导员, 3: 管理员）
     * @return 字符串角色（student, college, school）
     */
    private String convertRole(Integer role) {
        switch (role) {
            case 1:
                return "student";
            case 2:
                return "college";
            case 3:
                return "school";
            default:
                return null;
        }
    }

    /**
     * MD5加密方法
     * @param input 输入字符串
     * @return MD5加密后的32位十六进制字符串
     */
    private String md5Encrypt(String input) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] array = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : array) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 encryption failed", e);
        }
    }

    /**
     * 用户注册
     * @param user 用户对象
     * @return 注册是否成功
     */
    @Override
    public boolean register(User user) {
        // 检查用户名是否已存在
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", user.getUsername());
        if (baseMapper.selectOne(wrapper) != null) {
            return false;
        }

        // 校验role字段
        String role = user.getRole();
        if (role == null || (!"student".equals(role) && !"college".equals(role) && !"school".equals(role))) {
            throw new IllegalArgumentException("Invalid role value: " + role);
        }

        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return save(user);
    }

    /**
     * 根据用户名获取用户信息
     * @param username 用户名
     * @return 用户对象
     */
    @Override
    public User getByUsername(String username) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        return baseMapper.selectOne(wrapper);
    }

    /**
     * 根据学生ID获取用户信息
     * @param studentId 学生ID
     * @return 用户对象
     */
    @Override
    public User getByStudentId(String studentId) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("student_id", studentId);
        return baseMapper.selectOne(wrapper);
    }

    /**
     * 保存用户信息
     * @param entity 用户对象
     * @return 保存是否成功
     */
    @Override
    public boolean save(User entity) {
        return super.save(entity);
    }

    /**
     * 根据ID更新用户信息
     * @param entity 用户对象
     * @return 更新是否成功
     */
    @Override
    public boolean updateById(User entity) {
        // 校验role字段
        String role = entity.getRole();
        if (role != null && (!"student".equals(role) && !"college".equals(role) && !"school".equals(role))) {
            throw new IllegalArgumentException("Invalid role value: " + role);
        }
        return super.updateById(entity);
    }

    /**
     * 根据ID删除用户
     * @param id 用户ID
     * @return 删除是否成功
     */
    @Override
    public boolean removeById(Serializable id) {
        return super.removeById(id);
    }
}
