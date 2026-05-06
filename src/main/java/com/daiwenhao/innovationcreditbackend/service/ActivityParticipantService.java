package com.daiwenhao.innovationcreditbackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.daiwenhao.innovationcreditbackend.entity.ActivityParticipant;

import java.util.List;

/**
 * 活动参与者服务接口
 */
public interface ActivityParticipantService extends IService<ActivityParticipant> {

    /**
     * 根据活动ID获取参与者列表
     * @param activityId 活动ID
     * @return 参与者列表
     */
    List<ActivityParticipant> getByActivityId(Long activityId);

    /**
     * 根据学生ID获取参与的活动列表
     * @param studentId 学生ID
     * @return 参与的活动列表
     */
    List<ActivityParticipant> getByStudentId(String studentId);

    /**
     * 检查学生是否已经是某个活动的参与者
     * @param activityId 活动ID
     * @param studentId 学生ID
     * @return true表示已参与，false表示未参与
     */
    boolean existsByActivityIdAndStudentId(Long activityId, String studentId);

    /**
     * 更新参与者信息（包括重新计算学分）
     * @param participant 参与者信息
     * @return 是否更新成功
     */
    boolean updateParticipant(ActivityParticipant participant);
}
