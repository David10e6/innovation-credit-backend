package com.daiwenhao.innovationcreditbackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.daiwenhao.innovationcreditbackend.entity.CreditApplication;

import java.util.List;
import java.util.Map;

/**
 * 学分申请服务接口
 * 定义学分申请相关的业务逻辑方法，包括申请、撤回、重新提交、查询等操作
 */
public interface CreditApplicationService extends IService<CreditApplication> {

    /**
     * 申请校内活动学分
     * @param studentId 学生学号
     * @param activityId 活动ID
     * @return 申请是否成功
     */
    boolean applyForInternalActivity(String studentId, Long activityId);
    
    /**
     * 申请校外活动学分
     * @param application 学分申请对象
     * @return 申请是否成功
     */
    boolean applyForExternalActivity(CreditApplication application);
    
    /**
     * 申请校外活动学分（支持指定获奖名次）
     * @param application 学分申请对象
     * @param rankName 获奖名次（可选）
     * @return 申请是否成功
     */
    boolean applyForExternalActivity(CreditApplication application, String rankName);
    
    /**
     * 撤回学分申请
     * @param id 申请ID
     * @return 撤回是否成功
     */
    boolean withdrawApplication(Long id);
    
    /**
     * 重新提交学分申请
     * @param application 学分申请对象
     * @return 重新提交是否成功
     */
    boolean resubmitApplication(CreditApplication application);
    
    /**
     * 修改驳回的学分申请
     * @param application 学分申请对象
     * @return 修改是否成功
     */
    boolean modifyRejectedApplication(CreditApplication application);
    
    /**
     * 修改驳回的学分申请（支持指定获奖名次）
     * @param application 学分申请对象
     * @param rankName 获奖名次（可选）
     * @return 修改是否成功
     */
    boolean modifyRejectedApplication(CreditApplication application, String rankName);
    
    /**
     * 获取学生的学分申请列表（只返回审核通过和免审核的记录）
     * @param studentId 学生学号
     * @return 学分申请列表
     */
    List<CreditApplication> getStudentApplications(String studentId);
    
    /**
     * 获取学生的所有学分申请记录
     * @param studentId 学生学号
     * @return 学分申请列表
     */
    List<CreditApplication> getAllStudentApplications(String studentId);
    
    /**
     * 获取学院的学分申请列表
     * @param collegeId 学院ID
     * @return 学分申请列表
     */
    List<CreditApplication> getCollegeApplications(Long collegeId);
    
    /**
     * 获取学校的学分申请列表
     * @return 学分申请列表
     */
    List<CreditApplication> getSchoolApplications();
    
    /**
     * 根据条件查询学分申请
     * @param conditions 查询条件
     * @return 学分申请列表
     */
    List<CreditApplication> queryApplications(Map<String, Object> conditions);
    
    /**
     * 检查是否存在重复申请
     * @param studentId 学生学号
     * @param activityId 活动ID
     * @return 是否存在重复申请
     */
    boolean checkDuplicateApplication(String studentId, Long activityId);
    
    /**
     * 删除学分申请
     * @param id 申请ID
     * @return 删除是否成功
     */
    boolean deleteApplication(Long id);
}
