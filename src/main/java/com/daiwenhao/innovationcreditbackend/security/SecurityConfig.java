package com.daiwenhao.innovationcreditbackend.security;

import com.daiwenhao.innovationcreditbackend.service.UserService;
import com.daiwenhao.innovationcreditbackend.utils.JwtUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(UserService userService, JwtUtils jwtUtils) {
        return new JwtAuthenticationFilter(userService, jwtUtils);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        http
            // 1. 先配置跨域（必须放在最前面，避免被覆盖）
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            // 2. 关闭CSRF（前后端分离必关）
            .csrf(csrf -> csrf.disable())
            // 3. 配置接口权限（精确匹配路径）
            .authorizeHttpRequests(auth -> auth
                // 关键：放行认证相关接口
                .requestMatchers("/auth/**").permitAll()
                // 放行文件上传接口
                .requestMatchers("/file-upload/**").permitAll()
                // 放行静态资源
                .requestMatchers("/uploads/**").permitAll()
                // 学生端接口 - 管理员和辅导员也可以访问
                .requestMatchers("/student/**").hasAnyAuthority("ROLE_student", "ROLE_college", "ROLE_school")
                // 学院列表接口 - 管理员和辅导员都可以访问
                .requestMatchers("/college/list").hasAnyAuthority("ROLE_college", "ROLE_school")
                // 其他辅导员端接口
                .requestMatchers("/college/**").hasAuthority("ROLE_college")
                // 管理员端接口
                .requestMatchers("/admin/**").hasAuthority("ROLE_school")
                // 辅导员端接口
                .requestMatchers("/counselor/**").hasAnyAuthority("ROLE_college", "ROLE_school")
                // 活动接口
                .requestMatchers("/activity/**").permitAll()
                // 学分申请接口
                .requestMatchers("/credit-application/**").permitAll()
                // 学分规则接口
                .requestMatchers("/credit-rule/**").permitAll()
                // 学分统计接口
                .requestMatchers("/credit-stats/**").permitAll()
                // 学分统计接口（兼容路径）
                .requestMatchers("/credit/**").permitAll()
                // 学分同步接口
                .requestMatchers("/credit-sync/**").permitAll()
                // 通知接口
                .requestMatchers("/notice/**").permitAll()
                // Excel导入接口
                .requestMatchers("/excel/**").permitAll()
                // 审核接口
                .requestMatchers("/audit/college").hasAuthority("ROLE_college")
                .requestMatchers("/audit/college/**").hasAuthority("ROLE_college")
                .requestMatchers("/audit/school").hasAuthority("ROLE_school")
                .requestMatchers("/audit/school/**").hasAuthority("ROLE_school")
                .requestMatchers("/audit/final").hasAuthority("ROLE_school")
                .requestMatchers("/audit/final/**").hasAuthority("ROLE_school")

                // 其他所有接口需要认证
                .anyRequest().authenticated()
            )
            .formLogin(form -> form.disable())
            .httpBasic(httpBasic -> httpBasic.disable())
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // 4. 配置跨域规则（和Security绑定，不会被覆盖）
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // 允许前端5173域名（精准配置，比*更安全）
        config.setAllowedOriginPatterns(Arrays.asList("http://localhost:5173"));
        // 允许携带Cookie/Token
        config.setAllowCredentials(true);
        // 允许所有请求方法（GET/POST/PUT/DELETE等）
        config.setAllowedMethods(Arrays.asList("*"));
        // 允许所有请求头（包括Authorization、Content-Type）
        config.setAllowedHeaders(Arrays.asList("*"));
        // 预检请求缓存1小时，减少请求次数
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 所有接口都应用跨域规则
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
