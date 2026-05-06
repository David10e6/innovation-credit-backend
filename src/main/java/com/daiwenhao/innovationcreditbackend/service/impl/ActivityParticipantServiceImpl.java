package com.daiwenhao.innovationcreditbackend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.daiwenhao.innovationcreditbackend.dao.ActivityMapper;
import com.daiwenhao.innovationcreditbackend.dao.ActivityParticipantMapper;
import com.daiwenhao.innovationcreditbackend.entity.Activity;
import com.daiwenhao.innovationcreditbackend.entity.ActivityParticipant;
import com.daiwenhao.innovationcreditbackend.entity.CreditRule;
import com.daiwenhao.innovationcreditbackend.entity.Student;
import com.daiwenhao.innovationcreditbackend.service.ActivityParticipantService;
import com.daiwenhao.innovationcreditbackend.service.CreditRuleService;
import com.daiwenhao.innovationcreditbackend.service.StudentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 活动参与者服务实现类
 */
@Service
public class ActivityParticipantServiceImpl extends ServiceImpl<ActivityParticipantMapper, ActivityParticipant> implements ActivityParticipantService {

    @Resource
    private ActivityParticipantMapper activityParticipantMapper;

    @Resource
    private ActivityMapper activityMapper;

    @Resource
    private CreditRuleService creditRuleService;

    @Resource
    private StudentService studentService;

    @Override
    public List<ActivityParticipant> getByActivityId(Long activityId) {
        return baseMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ActivityParticipant>().eq("activity_id", activityId));
    }

    @Override
    public List<ActivityParticipant> getByStudentId(String studentId) {
        return baseMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ActivityParticipant>().eq("student_id", studentId));
    }

    @Override
    public boolean existsByActivityIdAndStudentId(Long activityId, String studentId) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ActivityParticipant> queryWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ActivityParticipant>()
                .eq("activity_id", activityId)
                .eq("student_id", studentId);
        return baseMapper.selectCount(queryWrapper) > 0;
    }

    @Override
    @Transactional
    public boolean updateParticipant(ActivityParticipant participant) {
        // 获取旧的参与者信息
        ActivityParticipant oldParticipant = baseMapper.selectById(participant.getId());
        if (oldParticipant == null) {
            throw new RuntimeException("参与者不存在");
        }

        // 获取活动信息（直接使用 Mapper）
        Activity activity = activityMapper.selectById(participant.getActivityId());
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }

        // 获取学生信息
        Student student = studentService.getByStudentId(participant.getStudentId());
        if (student == null) {
            throw new RuntimeException("学生不存在");
        }

        // 计算旧学分
        double oldCredit = oldParticipant.getFinalCredit() != null ? oldParticipant.getFinalCredit() : 0.0;

        // 根据新的获奖名次计算学分
        CreditRule creditRule = creditRuleService.getCreditRule(
            activity.getType(), 
            activity.getLevel(), 
            participant.getRankName()
        );
        double newCredit = creditRule != null ? creditRule.getCredit() : 0.0;
        participant.setFinalCredit(newCredit);

        // 更新学生总学分（先扣旧的，再加新的）
        if (student != null) {
            double currentTotalCredit = student.getTotalCredit() != null ? student.getTotalCredit() : 0.0;
            double newTotalCredit = Math.max(0, currentTotalCredit - oldCredit + newCredit);
            student.setTotalCredit(newTotalCredit);
            studentService.updateById(student);
        }

        // 补充活动相关信息
        participant.setActivityName(activity.getName());
        participant.setActivityType(activity.getType());
        participant.setActivityLevel(activity.getLevel());

        // 更新参与者信息
        return baseMapper.updateById(participant) > 0;
    }
}
