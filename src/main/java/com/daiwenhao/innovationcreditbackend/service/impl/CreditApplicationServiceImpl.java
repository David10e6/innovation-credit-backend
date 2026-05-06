package com.daiwenhao.innovationcreditbackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.daiwenhao.innovationcreditbackend.dao.CreditApplicationMapper;
import com.daiwenhao.innovationcreditbackend.entity.Activity;
import com.daiwenhao.innovationcreditbackend.entity.CreditApplication;
import com.daiwenhao.innovationcreditbackend.entity.CreditRule;
import com.daiwenhao.innovationcreditbackend.entity.Student;
import com.daiwenhao.innovationcreditbackend.service.ActivityService;
import com.daiwenhao.innovationcreditbackend.service.CreditApplicationService;
import com.daiwenhao.innovationcreditbackend.service.CreditRuleService;
import com.daiwenhao.innovationcreditbackend.service.StudentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 学分申请服务实现类
 * 负责处理学分申请相关的业务逻辑，包括申请校内活动学分、申请校外活动学分、查询申请记录等操作
 */
@Service
public class CreditApplicationServiceImpl extends ServiceImpl<CreditApplicationMapper, CreditApplication> implements CreditApplicationService {

    @Resource
    private ActivityService activityService;

    @Resource
    private StudentService studentService;

    @Resource
    private CreditRuleService creditRuleService;

    /**
     * 申请校内活动学分
     * @param studentId 学生ID
     * @param activityId 活动ID
     * @return 是否申请成功
     */
    @Override
    @Transactional
    public boolean applyForInternalActivity(String studentId, Long activityId) {
        // 数据校验
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateStudentId(studentId);
        if (activityId == null) {
            throw new com.daiwenhao.innovationcreditbackend.exception.ValidationException("活动ID不能为空");
        }

        // 检查是否重复申请
        if (checkDuplicateApplication(studentId, activityId)) {
            throw new com.daiwenhao.innovationcreditbackend.exception.BusinessException("您已申请过该活动的学分");
        }

        // 获取活动信息
        Activity activity = activityService.getById(activityId);
        if (activity == null || activity.getEntryStatus() != 1) {
            throw new com.daiwenhao.innovationcreditbackend.exception.BusinessException("活动不存在或未录入");
        }

        // 获取学生信息
        QueryWrapper<Student> studentWrapper = new QueryWrapper<>();
        studentWrapper.eq("student_id", studentId);
        Student student = studentService.getOne(studentWrapper);
        if (student == null) {
            throw new com.daiwenhao.innovationcreditbackend.exception.BusinessException("学生信息不存在");
        }

        // 根据学分规则计算学分（默认获奖名次为"参与奖"）
        String rankName = "参与奖";
        CreditRule creditRule = creditRuleService.getCreditRule(activity.getType(), activity.getLevel(), rankName);
        double credit = 0.0;
        if (creditRule != null) {
            credit = creditRule.getCredit();
        }

        // 创建申请记录
        CreditApplication application = new CreditApplication();
        application.setStudentId(studentId);
        application.setActivityId(activityId);
        application.setActivityName(activity.getName());
        application.setActivityType(activity.getType());
        application.setLevel(activity.getLevel());
        application.setOrganizer(activity.getOrganizer());
        application.setParticipationTime(activity.getStartTime());
        application.setApplyCredit(credit);
        application.setAuditStatus(1); // 免审通过
        application.setCollegeId(student.getCollegeId());
        application.setApplyTime(new Date());
        application.setStatus(0); // 进行中

        boolean saveResult = save(application);
        if (saveResult) {
            // 更新学生总学分
            double currentTotalCredit = student.getTotalCredit() != null ? student.getTotalCredit() : 0.0;
            double newTotalCredit = currentTotalCredit + credit;
            student.setTotalCredit(newTotalCredit);
            studentService.updateById(student);
        }
        return saveResult;
    }

    /**
     * 申请校外活动学分
     * @param application 学分申请对象
     * @return 是否申请成功
     */
    @Override
    @Transactional
    public boolean applyForExternalActivity(CreditApplication application) {
        return applyForExternalActivity(application, null);
    }
    
    /**
     * 申请校外活动学分（支持指定获奖名次）
     * @param application 学分申请对象
     * @param rankName 获奖名次（可选）
     * @return 是否申请成功
     */
    @Override
    @Transactional
    public boolean applyForExternalActivity(CreditApplication application, String rankName) {
        // 数据校验
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateStudentId(application.getStudentId());
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("活动名称", application.getActivityName());
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("活动类型", application.getActivityType());
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("活动级别", application.getLevel());
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("主办方", application.getOrganizer());
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("参与时间", application.getParticipationTime());
        
        // 处理学分计算：如果前端传了 applyCredit 就用前端的，否则根据活动信息计算
        Double applyCredit = application.getApplyCredit();
        if (applyCredit == null || applyCredit <= 0) {
            // 如果没有传入 rankName，默认使用"参与奖"来计算学分
            if (rankName == null || rankName.trim().isEmpty()) {
                rankName = "参与奖";
            }
            CreditRule creditRule = creditRuleService.getCreditRule(
                    application.getActivityType(), 
                    application.getLevel(), 
                    rankName);
            if (creditRule != null) {
                applyCredit = creditRule.getCredit();
            } else {
                applyCredit = 0.1; // 默认0.1
            }
        }
        
        // 验证申请学分：0.1的倍数，最少为0.1
        if (applyCredit < 0.1) {
            throw new com.daiwenhao.innovationcreditbackend.exception.ValidationException("申请学分最少为0.1");
        }
        if (Math.round(applyCredit * 10) % 1 != 0) {
            throw new com.daiwenhao.innovationcreditbackend.exception.ValidationException("申请学分必须为0.1的倍数");
        }
        
        application.setApplyCredit(applyCredit);
        
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("个人角色", application.getRole());
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("佐证材料", application.getProofPath());

        // 设置申请时间和状态
        application.setApplyTime(new Date());
        // 忽略对status字段的修改，只设置audit_status和audit_level
        application.setAuditStatus(0); // 待审核
        application.setAuditLevel(1); // 默认院级审核

        // 获取学生信息，设置学院ID
        QueryWrapper<Student> studentWrapper = new QueryWrapper<>();
        studentWrapper.eq("student_id", application.getStudentId());
        Student student = studentService.getOne(studentWrapper);
        if (student != null) {
            application.setCollegeId(student.getCollegeId());
        }

        return save(application);
    }

    /**
     * 撤回学分申请
     * @param id 申请ID
     * @return 是否撤回成功
     */
    @Override
    public boolean withdrawApplication(Long id) {
        CreditApplication application = getById(id);
        if (application != null && application.getAuditStatus() == 0) {
            application.setStatus(2); // 终止
            return updateById(application);
        }
        return false;
    }

    /**
     * 重新提交学分申请
     * @param application 学分申请对象
     * @return 是否提交成功
     */
    @Override
    public boolean resubmitApplication(CreditApplication application) {
        CreditApplication oldApplication = getById(application.getId());
        if (oldApplication != null && oldApplication.getAuditStatus() == 3) {
            oldApplication.setAuditStatus(1); // 重置为审核中
            oldApplication.setAuditOpinion(null);
            oldApplication.setCollegeAuditorUsername(null);
            oldApplication.setSchoolAuditorUsername(null);
            oldApplication.setCollegeAuditTime(null);
            oldApplication.setCollegeAuditOpinion(null);
            oldApplication.setSchoolAuditTime(null);
            oldApplication.setSchoolAuditOpinion(null);
            oldApplication.setAuditTime(null);
            // 忽略对status字段的修改
            return updateById(oldApplication);
        }
        return false;
    }
    
    /**
     * 修改驳回的学分申请
     * @param application 学分申请对象
     * @return 修改是否成功
     */
    @Override
    @Transactional
    public boolean modifyRejectedApplication(CreditApplication application) {
        return modifyRejectedApplication(application, null);
    }
    
    /**
     * 修改驳回的学分申请（支持指定获奖名次）
     * @param application 学分申请对象
     * @param rankName 获奖名次（可选）
     * @return 修改是否成功
     */
    @Override
    @Transactional
    public boolean modifyRejectedApplication(CreditApplication application, String rankName) {
        CreditApplication oldApplication = getById(application.getId());
        if (oldApplication != null && oldApplication.getAuditStatus() == 3) {
            // 更新申请信息
            oldApplication.setActivityName(application.getActivityName());
            oldApplication.setActivityType(application.getActivityType());
            oldApplication.setLevel(application.getLevel());
            oldApplication.setOrganizer(application.getOrganizer());
            oldApplication.setParticipationTime(application.getParticipationTime());
            oldApplication.setRole(application.getRole());
            oldApplication.setProofPath(application.getProofPath());
            
            // 处理学分计算：如果前端传了 applyCredit 就用前端的，否则根据活动信息计算
            Double applyCredit = application.getApplyCredit();
            if (applyCredit == null || applyCredit <= 0) {
                // 如果没有传入 rankName，默认使用"参与奖"来计算学分
                if (rankName == null || rankName.trim().isEmpty()) {
                    rankName = "参与奖";
                }
                CreditRule creditRule = creditRuleService.getCreditRule(
                        application.getActivityType(), 
                        application.getLevel(), 
                        rankName);
                if (creditRule != null) {
                    applyCredit = creditRule.getCredit();
                } else {
                    applyCredit = 0.1; // 默认0.1
                }
            }
            
            // 验证申请学分：0.1的倍数，最少为0.1
            if (applyCredit < 0.1) {
                throw new com.daiwenhao.innovationcreditbackend.exception.ValidationException("申请学分最少为0.1");
            }
            if (Math.round(applyCredit * 10) % 1 != 0) {
                throw new com.daiwenhao.innovationcreditbackend.exception.ValidationException("申请学分必须为0.1的倍数");
            }
            
            oldApplication.setApplyCredit(applyCredit);
            
            // 重置审核状态
            oldApplication.setAuditStatus(1); // 重置为审核中
            oldApplication.setAuditOpinion(null);
            oldApplication.setCollegeAuditorUsername(null);
            oldApplication.setSchoolAuditorUsername(null);
            oldApplication.setCollegeAuditTime(null);
            oldApplication.setCollegeAuditOpinion(null);
            oldApplication.setSchoolAuditTime(null);
            oldApplication.setSchoolAuditOpinion(null);
            oldApplication.setAuditTime(null);
            // 忽略对status字段的修改
            // 保持审核层级为1（院级审核）
            oldApplication.setAuditLevel(1);
            
            return updateById(oldApplication);
        }
        return false;
    }

    /**
     * 获取学生的学分申请记录（只返回审核通过和免审核的记录）
     * @param studentId 学生ID
     * @return 学分申请记录列表
     */
    @Override
    public List<CreditApplication> getStudentApplications(String studentId) {
        QueryWrapper<CreditApplication> wrapper = new QueryWrapper<>();
        wrapper.eq("student_id", studentId);
        // 只返回审核通过的申请和校内的免审核学分记录
        wrapper.and(i -> i.eq("audit_status", 2).or(j -> j.isNotNull("activity_id").eq("audit_status", 1)));
        wrapper.orderByDesc("apply_time");
        return baseMapper.selectList(wrapper);
    }
    
    /**
     * 获取学生的所有学分申请记录
     * @param studentId 学生ID
     * @return 学分申请记录列表
     */
    @Override
    public List<CreditApplication> getAllStudentApplications(String studentId) {
        QueryWrapper<CreditApplication> wrapper = new QueryWrapper<>();
        wrapper.eq("student_id", studentId);
        wrapper.orderByDesc("apply_time");
        return baseMapper.selectList(wrapper);
    }

    /**
     * 获取学院的学分申请记录
     * @param collegeId 学院ID
     * @return 学分申请记录列表
     */
    @Override
    public List<CreditApplication> getCollegeApplications(Long collegeId) {
        QueryWrapper<CreditApplication> wrapper = new QueryWrapper<>();
        wrapper.eq("college_id", collegeId);
        wrapper.orderByDesc("apply_time");
        return baseMapper.selectList(wrapper);
    }

    /**
     * 获取学校的学分申请记录
     * @return 学分申请记录列表
     */
    @Override
    public List<CreditApplication> getSchoolApplications() {
        QueryWrapper<CreditApplication> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("apply_time");
        return baseMapper.selectList(wrapper);
    }

    /**
     * 查询学分申请记录
     * @param conditions 查询条件
     * @return 学分申请记录列表
     */
    @Override
    public List<CreditApplication> queryApplications(Map<String, Object> conditions) {
        QueryWrapper<CreditApplication> wrapper = new QueryWrapper<>();

        if (conditions.containsKey("studentId")) {
            wrapper.eq("student_id", conditions.get("studentId"));
        }
        if (conditions.containsKey("collegeId")) {
            wrapper.eq("college_id", conditions.get("collegeId"));
        }
        if (conditions.containsKey("auditStatus")) {
            wrapper.eq("audit_status", conditions.get("auditStatus"));
        }
        if (conditions.containsKey("auditLevel")) {
            wrapper.eq("audit_level", conditions.get("auditLevel"));
        }
        if (conditions.containsKey("startTime")) {
            wrapper.ge("apply_time", conditions.get("startTime"));
        }
        if (conditions.containsKey("endTime")) {
            wrapper.le("apply_time", conditions.get("endTime"));
        }

        wrapper.orderByDesc("apply_time");
        return baseMapper.selectList(wrapper);
    }

    /**
     * 检查是否重复申请
     * @param studentId 学生ID
     * @param activityId 活动ID
     * @return 是否重复申请
     */
    @Override
    public boolean checkDuplicateApplication(String studentId, Long activityId) {
        QueryWrapper<CreditApplication> wrapper = new QueryWrapper<>();
        wrapper.eq("student_id", studentId);
        wrapper.eq("activity_id", activityId);
        wrapper.ne("status", 2); // 排除已终止的申请
        return count(wrapper) > 0;
    }
    
    /**
     * 删除学分申请
     * @param id 申请ID
     * @return 删除是否成功
     */
    @Override
    public boolean deleteApplication(Long id) {
        CreditApplication application = getById(id);
        if (application != null) {
            // 检查审核状态：通过审核的不能删除
            if (application.getAuditStatus() == 2) {
                throw new com.daiwenhao.innovationcreditbackend.exception.BusinessException("通过审核的学分申请不能删除");
            }
            // 未通过和被驳回的可以删除
            if (application.getAuditStatus() == 0 || application.getAuditStatus() == 3) {
                return removeById(id);
            }
        }
        return false;
    }

    /**
     * 保存学分申请
     * @param entity 学分申请对象
     * @return 是否保存成功
     */
    @Override
    public boolean save(CreditApplication entity) {
        return super.save(entity);
    }

    /**
     * 更新学分申请
     * @param entity 学分申请对象
     * @return 是否更新成功
     */
    @Override
    public boolean updateById(CreditApplication entity) {
        return super.updateById(entity);
    }

    /**
     * 删除学分申请
     * @param id 申请ID
     * @return 是否删除成功
     */
    @Override
    public boolean removeById(Serializable id) {
        return super.removeById(id);
    }
}
