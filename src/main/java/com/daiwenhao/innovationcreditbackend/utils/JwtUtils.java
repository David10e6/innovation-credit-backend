package com.daiwenhao.innovationcreditbackend.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 * 负责JWT token的生成、解析和验证
 */
@Component
public class JwtUtils {

    // 使用HS512算法生成的密钥
    private SecretKey secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS512);
    // token过期时间：7天
    private long expiration = 604800000; // 7天

    /**
     * 生成JWT token
     * @param username 用户名
     * @return JWT token字符串
     */
    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        return Jwts.builder()
                .setClaims(claims)  // 设置token的声明
                .setSubject(username)  // 设置token的主题（用户名）
                .setIssuedAt(new Date())  // 设置token的签发时间
                .setExpiration(new Date(System.currentTimeMillis() + expiration))  // 设置token的过期时间
                .signWith(secretKey, SignatureAlgorithm.HS512)  // 使用密钥和HS512算法签名
                .compact();  // 生成最终的token字符串
    }

    /**
     * 从token中获取声明
     * @param token JWT token字符串
     * @return Claims对象，包含token中的所有声明
     */
    public Claims getClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)  // 设置用于验证签名的密钥
                .build()
                .parseClaimsJws(token)  // 解析token
                .getBody();  // 获取token的主体部分（声明）
    }

    /**
     * 从token中获取用户名
     * @param token JWT token字符串
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {
        return getClaimsFromToken(token).getSubject();
    }

    /**
     * 检查token是否过期
     * @param token JWT token字符串
     * @return token是否过期
     */
    public boolean isTokenExpired(String token) {
        Date expiration = getClaimsFromToken(token).getExpiration();
        return expiration.before(new Date());
    }

    /**
     * 验证token的有效性
     * @param token JWT token字符串
     * @param username 用户名
     * @return token是否有效
     */
    public boolean validateToken(String token, String username) {
        return username.equals(getUsernameFromToken(token)) && !isTokenExpired(token);
    }
}
