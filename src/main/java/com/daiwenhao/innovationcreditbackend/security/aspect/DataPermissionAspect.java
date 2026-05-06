package com.daiwenhao.innovationcreditbackend.security.aspect;

import com.daiwenhao.innovationcreditbackend.entity.User;
import com.daiwenhao.innovationcreditbackend.security.annotation.DataPermission;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class DataPermissionAspect {

    @Pointcut("@annotation(com.daiwenhao.innovationcreditbackend.security.annotation.DataPermission)")
    public void dataPermissionPointcut() {}

    @Before("dataPermissionPointcut() && @annotation(permission)")
    public void before(JoinPoint joinPoint, DataPermission permission) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof User) {
            User user = (User) principal;
            String role = user.getRole();
            
            if ("college".equals(role)) {
                // 学院端数据隔离，确保只能操作本院数据
                // 这里可以通过修改方法参数或设置ThreadLocal来实现数据隔离
                // 具体实现根据业务需求调整
                System.out.println("学院端数据权限控制: 学院ID=" + user.getCollegeId());
            } else if ("student".equals(role)) {
                // 学生端数据隔离，确保只能操作本人数据
                System.out.println("学生端数据权限控制: 学号=" + user.getStudentId());
            }
        }
    }
}
