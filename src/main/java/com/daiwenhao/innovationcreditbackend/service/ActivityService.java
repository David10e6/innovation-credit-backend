package com.daiwenhao.innovationcreditbackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.daiwenhao.innovationcreditbackend.entity.Activity;
import com.daiwenhao.innovationcreditbackend.entity.ActivityParticipant;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 活动服务接口
 * 定义活动相关的业务逻辑方法，包括保存活动、发布活动、下架活动、查询活动等操作
 */
public interface ActivityService extends IService<Activity> {

    /**
     * 保存活动及其参与者
     * @param activity 活动对象
     * @param participants 活动参与者列表
     * @return 保存是否成功
     */
    boolean saveActivityWithParticipants(Activity activity, List<ActivityParticipant> participants);
    
    /**
     * 发布活动
     * @param id 活动ID
     * @return 发布是否成功
     */
    boolean publishActivity(Long id);
    
    /**
     * 下架活动
     * @param id 活动ID
     * @return 下架是否成功
     */
    boolean offlineActivity(Long id);
    
    /**
     * 获取学生可参与的活动列表
     * @param studentId 学生学号
     * @return 活动列表
     */
    List<Activity> getStudentActivities(String studentId);
    
    /**
     * 获取学院的活动列表
     * @param collegeId 学院ID
     * @return 活动列表
     */
    List<Activity> getCollegeActivities(Long collegeId);
    
    /**
     * 获取学校的活动列表
     * @return 活动列表
     */
    List<Activity> getSchoolActivities();
    
    /**
     * 根据条件查询活动
     * @param conditions 查询条件
     * @return 活动列表
     */
    List<Activity> queryActivities(Map<String, Object> conditions);
    
    /**
     * 导入活动参与者
     * @param file 参与者文件
     * @param activityId 活动ID
     */
    void importParticipants(MultipartFile file, Long activityId);

    /**
     * 批量导入活动
     * @param file Excel文件
     * @return 导入结果
     */
    boolean importActivities(MultipartFile file);

    /**
     * 批量导入活动证明（同时导入活动和参与者）
     * @param activityFile 活动Excel文件
     * @param participantFile 参与者Excel文件
     * @return 导入结果
     */
    boolean importActivityProof(MultipartFile activityFile, MultipartFile participantFile);
    
    /**
     * 刷新活动缓存
     */
    void refreshActivityCache();
    
    /**
     * 批量添加参与者
     * @param activityId 活动ID
     * @param studentIds 学生ID列表
     * @return 添加是否成功
     */
    boolean addParticipants(Long activityId, List<String> studentIds);
    
    /**
     * 批量移除参与者
     * @param activityId 活动ID
     * @param studentIds 学生ID列表
     * @return 移除是否成功
     */
    boolean removeParticipants(Long activityId, List<String> studentIds);
    
    /**
     * 查询活动的所有参与者列表
     * @param activityId 活动ID
     * @return 参与者列表
     */
    List<ActivityParticipant> getActivityParticipants(Long activityId);
    
    /**
     * 批量导入学校内部活动参与者
     * @param file Excel文件
     * @return 导入结果，包含成功和失败的记录数
     */
    Map<String, Object> importInternalActivityParticipants(MultipartFile file);

    /**
     * 批量添加参与者（带名次）
     * @param activityId 活动ID
     * @param participants 参与者列表（包含名次）
     * @return 添加是否成功
     */
    boolean addParticipantsWithRank(Long activityId, List<ActivityParticipant> participants);
}
