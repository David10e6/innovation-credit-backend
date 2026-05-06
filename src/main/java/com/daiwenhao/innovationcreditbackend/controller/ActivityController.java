package com.daiwenhao.innovationcreditbackend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.daiwenhao.innovationcreditbackend.entity.Activity;
import com.daiwenhao.innovationcreditbackend.entity.ActivityParticipant;
import com.daiwenhao.innovationcreditbackend.entity.Student;
import com.daiwenhao.innovationcreditbackend.entity.User;
import com.daiwenhao.innovationcreditbackend.entity.dto.ActivityDTO;
import com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO;
import com.daiwenhao.innovationcreditbackend.exception.BusinessException;
import com.daiwenhao.innovationcreditbackend.exception.ValidationException;
import com.daiwenhao.innovationcreditbackend.service.ActivityParticipantService;
import com.daiwenhao.innovationcreditbackend.service.ActivityService;
import com.daiwenhao.innovationcreditbackend.service.CollegeService;
import com.daiwenhao.innovationcreditbackend.service.StudentService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 活动管理控制器
 * 负责处理活动相关的HTTP请求，包括活动的创建、更新、删除、发布、查询等操作
 */
@RestController
@RequestMapping("/activity")
public class ActivityController {

    @Resource
    private ActivityService activityService;
    
    @Resource
    private StudentService studentService;
    
    @Resource
    private CollegeService collegeService;

    @Resource
    private ActivityParticipantService activityParticipantService;

    /**
     * 新增活动
     * @param activity 活动对象
     * @return 响应结果
     */
    @PostMapping("/create")
    public ResponseVO save(@RequestBody Activity activity) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }

        User user = (User) principal;

        // 权限检查
        if ("student".equals(user.getRole())) {
            return ResponseVO.error("学生无权创建活动");
        } else if ("college".equals(user.getRole())) {
            // 辅导员只能创建本学院的活动，自动设置学院ID
            Long collegeId = user.getCollegeId();
            activity.setCollegeId(collegeId);

            // 自动填充主办方为学院名称
            com.daiwenhao.innovationcreditbackend.entity.College college = collegeService.getById(collegeId);
            if (college != null) {
                activity.setOrganizer(college.getName());
            }

            // 辅导员发布的活动默认为院级
            activity.setLevel("院级");
        }
        // 学校管理员可以创建任何学院的活动

        // 创建人信息已在service层处理

        // 验证必填字段
        try {
            validateActivityCreate(activity, user);
        } catch (Exception e) {
            return ResponseVO.error(e.getMessage());
        }

        boolean result = activityService.save(activity);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("保存失败");
        }
    }

    /**
     * 验证活动创建的必填字段和业务规则
     * @param activity 活动对象
     * @param user 当前用户
     */
    private void validateActivityCreate(Activity activity, User user) {
        // 验证必填字段
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("活动名称", activity.getActivityName());
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("活动类型", activity.getActivityType());
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("活动级别", activity.getLevel());
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("主办方", activity.getOrganizer());
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateActivityTime(activity.getStartTime(), activity.getEndTime());

        // 验证报名截止时间
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("报名截止时间", activity.getApplicationDeadline());

        // 验证学院与活动级别匹配
        String level = activity.getLevel();
        if ("院级".equals(level)) {
            // 院级活动必须有学院ID
            com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("所属学院", activity.getCollegeId());
        }

        // 如果是辅导员，验证学院与级别一致
        if ("college".equals(user.getRole())) {
            if (!"院级".equals(level)) {
                throw new com.daiwenhao.innovationcreditbackend.exception.ValidationException("辅导员只能创建院级活动");
            }
            if (!user.getCollegeId().equals(activity.getCollegeId())) {
                throw new com.daiwenhao.innovationcreditbackend.exception.ValidationException("辅导员只能创建本学院的活动");
            }
        }

        // 如果是学校管理员，验证校级活动和学院匹配
        if ("school".equals(user.getRole()) && "校级".equals(level)) {
            // 校级活动可以有或没有学院ID，不强制要求
        }
    }

    /**
     * 编辑活动信息
     * @param activity 活动对象
     * @return 响应结果
     */
    @PutMapping("/update")
    public ResponseVO update(@RequestBody Activity activity) {
        Long id = activity.getId();
        if (id == null) {
            return ResponseVO.error("活动ID不能为空");
        }
        // 验证活动是否存在
        Activity existingActivity = activityService.getById(id);
        if (existingActivity == null) {
            return ResponseVO.error("活动不存在");
        }

        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }

        User user = (User) principal;

        // 权限检查
        if ("college".equals(user.getRole())) {
            // 辅导员只能修改本学院的活动
            if (!user.getCollegeId().equals(existingActivity.getCollegeId())) {
                return ResponseVO.error("无权修改其他学院的活动");
            }

            // 辅导员编辑活动时，保持活动级别不变
            activity.setLevel(existingActivity.getLevel());
            activity.setCollegeId(existingActivity.getCollegeId());
        }
        // 学校管理员可以修改任何活动

        activity.setId(id);

        // 验证必填字段
        try {
            // 使用创建时的验证逻辑，但跳过权限相关验证（因为权限已在上面检查）
            validateActivityUpdate(activity);
        } catch (Exception e) {
            return ResponseVO.error(e.getMessage());
        }

        boolean result = activityService.updateById(activity);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("更新失败");
        }
    }

    /**
     * 验证活动更新的必填字段
     * @param activity 活动对象
     */
    private void validateActivityUpdate(Activity activity) {
        // 验证必填字段
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("活动名称", activity.getActivityName());
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("活动类型", activity.getActivityType());
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("活动级别", activity.getLevel());
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("主办方", activity.getOrganizer());
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateActivityTime(activity.getStartTime(), activity.getEndTime());

        // 验证报名截止时间
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("报名截止时间", activity.getApplicationDeadline());

        // 验证学院与活动级别匹配
        String level = activity.getLevel();
        if ("院级".equals(level)) {
            // 院级活动必须有学院ID
            com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("所属学院", activity.getCollegeId());
        }
    }

    /**
     * 删除活动
     * @param id 活动ID
     * @return 响应结果
     */
    @DeleteMapping("/delete/{id}")
    public ResponseVO delete(@PathVariable Long id) {
        // 验证活动是否存在
        Activity existingActivity = activityService.getById(id);
        if (existingActivity == null) {
            return ResponseVO.error("活动不存在");
        }
        
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        
        // 权限检查
        if ("college".equals(user.getRole())) {
            // 辅导员只能删除本学院的活动
            if (!user.getCollegeId().equals(existingActivity.getCollegeId())) {
                return ResponseVO.error("无权删除其他学院的活动");
            }
        }
        // 学校管理员可以删除任何活动
        
        boolean result = activityService.removeById(id);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("删除失败");
        }
    }

    /**
     * 查询活动详情（包含已选参与者列表）
     * @param id 活动ID
     * @return 响应结果，包含活动对象和参与者列表
     */
    @GetMapping("/detail/{id}")
    public ResponseVO getById(@PathVariable Long id) {
        Activity activity = activityService.getById(id);
        if (activity == null) {
            return ResponseVO.error("活动不存在");
        }
        
        // 获取参与者列表
        List<ActivityParticipant> participants = activityService.getActivityParticipants(id);
        
        // 构建响应数据
        Map<String, Object> data = new java.util.HashMap<>();
        data.put("activity", activity);
        data.put("participants", participants);
        
        return ResponseVO.success(data);
    }

    /**
     * 分页查询活动列表（支持按创建人ID/类型筛选）
     * @param pageNum 当前页码
     * @param pageSize 每页大小
     * @param current 当前页码（兼容旧参数）
     * @param size 每页大小（兼容旧参数）
     * @param creatorId 创建人ID（可选）
     * @param creatorType 创建人类型（可选）
     * @return 响应结果，包含分页数据
     */
    @GetMapping("/list")
    public ResponseVO getList(@RequestParam(required = false, defaultValue = "1") Integer pageNum, 
                             @RequestParam(required = false, defaultValue = "10") Integer pageSize, 
                             @RequestParam(required = false) Integer current, 
                             @RequestParam(required = false) Integer size, 
                             @RequestParam(required = false) Long creatorId, 
                             @RequestParam(required = false) String creatorType) {
        // 优先使用pageNum和pageSize参数，兼容current和size参数
        int page = pageNum != null ? pageNum : (current != null ? current : 1);
        int limit = pageSize != null ? pageSize : (size != null ? size : 10);
        
        IPage<Activity> pageInfo = new Page<>(page, limit);
        
        // 构建查询条件
        Map<String, Object> conditions = new java.util.HashMap<>();
        if (creatorId != null) {
            conditions.put("creatorId", creatorId);
        }
        if (creatorType != null) {
            conditions.put("creatorType", creatorType);
        }
        
        // 执行查询
        List<Activity> activities = activityService.queryActivities(conditions);
        pageInfo.setRecords(activities);
        pageInfo.setTotal(activities.size());
        
        return ResponseVO.success(pageInfo);
    }

    /**
     * 批量添加参与者
     * @param activityId 活动ID
     * @param studentIds 学生ID列表
     * @return 响应结果
     */
    @PostMapping("/participants/{activityId}")
    public ResponseVO addParticipants(@PathVariable Long activityId, @RequestBody Object request) {
        try {
            // 权限检查：只有管理员可以添加
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (!(principal instanceof User)) {
                return ResponseVO.error("未授权访问");
            }
            User user = (User) principal;
            
            if (!"school".equals(user.getRole())) {
                return ResponseVO.error("只有管理员可以添加参与者");
            }
            
            // 验证活动是否存在
            Activity existingActivity = activityService.getById(activityId);
            if (existingActivity == null) {
                return ResponseVO.error("活动不存在");
            }
            
            java.util.List<String> studentIds;
            if (request instanceof java.util.List) {
                studentIds = (java.util.List<String>) request;
            } else if (request instanceof java.util.Map) {
                java.util.Map<String, java.util.List<String>> requestMap = (java.util.Map<String, java.util.List<String>>) request;
                studentIds = requestMap.get("studentIds");
            } else {
                return ResponseVO.error("请求格式错误");
            }

            if (studentIds == null || studentIds.isEmpty()) {
                return ResponseVO.error("学生ID列表不能为空");
            }

            boolean result = activityService.addParticipants(activityId, studentIds);
            if (result) {
                return ResponseVO.success();
            } else {
                return ResponseVO.error("添加参与者失败");
            }
        } catch (ValidationException e) {
            return ResponseVO.error(e.getMessage());
        } catch (BusinessException e) {
            return ResponseVO.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            String errorMessage = e.getMessage();
            if (errorMessage == null || errorMessage.contains("序列化") || errorMessage.contains("serialize")) {
                errorMessage = "处理请求时发生内部错误";
            }
            return ResponseVO.error(errorMessage);
        }
    }

    /**
     * 批量添加参与者（带名次）
     * @param activityId 活动ID
     * @param participants 参与者列表
     * @return 响应结果
     */
    @PostMapping("/participants/{activityId}/with-rank")
    public ResponseVO addParticipantsWithRank(@PathVariable Long activityId, @RequestBody List<ActivityParticipant> participants) {
        try {
            // 权限检查：只有管理员可以添加
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (!(principal instanceof User)) {
                return ResponseVO.error("未授权访问");
            }
            User user = (User) principal;
            
            if (!"school".equals(user.getRole())) {
                return ResponseVO.error("只有管理员可以添加参与者");
            }
            
            // 验证活动是否存在
            Activity existingActivity = activityService.getById(activityId);
            if (existingActivity == null) {
                return ResponseVO.error("活动不存在");
            }
            
            boolean result = activityService.addParticipantsWithRank(activityId, participants);
            if (result) {
                return ResponseVO.success();
            } else {
                return ResponseVO.error("添加参与者失败");
            }
        } catch (Exception e) {
            return ResponseVO.error(e.getMessage());
        }
    }

    /**
     * 移除活动参与者
     * @param activityId 活动ID
     * @param studentId 学生ID
     * @return 响应结果
     */
    @DeleteMapping("/participants/{activityId}/{studentId}")
    public ResponseVO removeParticipant(@PathVariable Long activityId, @PathVariable String studentId) {
        try {
            // 权限检查：只有管理员可以删除
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (!(principal instanceof User)) {
                return ResponseVO.error("未授权访问");
            }
            User user = (User) principal;
            
            if (!"school".equals(user.getRole())) {
                return ResponseVO.error("只有管理员可以移除参与者");
            }
            
            // 验证活动是否存在
            Activity existingActivity = activityService.getById(activityId);
            if (existingActivity == null) {
                return ResponseVO.error("活动不存在");
            }
            
            // 将单个学生ID包装成列表
            List<String> studentIds = new java.util.ArrayList<>();
            studentIds.add(studentId);
            boolean result = activityService.removeParticipants(activityId, studentIds);
            if (result) {
                return ResponseVO.success();
            } else {
                return ResponseVO.error("移除参与者失败");
            }
        } catch (Exception e) {
            return ResponseVO.error(e.getMessage());
        }
    }

    /**
     * 更新活动参与者信息（支持修改获奖名次并重新计算学分）
     * @param participant 参与者信息
     * @return 响应结果
     */
    @PutMapping("/participants")
    public ResponseVO updateParticipant(@RequestBody ActivityParticipant participant) {
        try {
            // 权限检查：只有管理员可以更新
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (!(principal instanceof User)) {
                return ResponseVO.error("未授权访问");
            }
            User user = (User) principal;
            
            if (!"school".equals(user.getRole())) {
                return ResponseVO.error("只有管理员可以更新参与者");
            }
            
            // 验证活动是否存在
            Activity existingActivity = activityService.getById(participant.getActivityId());
            if (existingActivity == null) {
                return ResponseVO.error("活动不存在");
            }
            
            boolean result = activityParticipantService.updateParticipant(participant);
            if (result) {
                return ResponseVO.success();
            } else {
                return ResponseVO.error("更新参与者失败");
            }
        } catch (Exception e) {
            return ResponseVO.error(e.getMessage());
        }
    }

    /**
     * 查询该活动的所有参与者列表
     * @param activityId 活动ID
     * @return 响应结果，包含参与者列表
     */
    @GetMapping("/participants/{activityId}")
    public ResponseVO getParticipants(@PathVariable Long activityId) {
        try {
            // 权限检查：只有管理员可以查看
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (!(principal instanceof User)) {
                return ResponseVO.error("未授权访问");
            }
            User user = (User) principal;
            
            if (!"school".equals(user.getRole())) {
                return ResponseVO.error("只有管理员可以查看参与者列表");
            }
            
            // 验证活动是否存在
            Activity existingActivity = activityService.getById(activityId);
            if (existingActivity == null) {
                return ResponseVO.error("活动不存在");
            }
            
            List<ActivityParticipant> participants = activityService.getActivityParticipants(activityId);
            return ResponseVO.success(participants);
        } catch (Exception e) {
            return ResponseVO.error(e.getMessage());
        }
    }

    /**
     * 发布活动
     * @param id 活动ID
     * @return 响应结果
     */
    @PostMapping("/publish/{id}")
    public ResponseVO publish(@PathVariable Long id) {
        boolean result = activityService.publishActivity(id);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("发布失败");
        }
    }

    /**
     * 下架活动
     * @param id 活动ID
     * @return 响应结果
     */
    @PostMapping("/offline/{id}")
    public ResponseVO offline(@PathVariable Long id) {
        boolean result = activityService.offlineActivity(id);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("下架失败");
        }
    }

    /**
     * 获取学生可申请的活动
     * @param studentId 学生ID
     * @return 响应结果，包含活动列表
     */
    @GetMapping("/student/{studentId}")
    public ResponseVO getStudentActivities(@PathVariable String studentId) {
        List<Activity> activities = activityService.getStudentActivities(studentId);
        return ResponseVO.success(activities);
    }

    /**
     * 获取学院活动
     * @param collegeId 学院ID
     * @return 响应结果，包含活动列表
     */
    @GetMapping("/college/{collegeId}")
    public ResponseVO getCollegeActivities(@PathVariable Long collegeId) {
        try {
            List<Activity> activities = activityService.getCollegeActivities(collegeId);
            List<ActivityDTO> activityDTOs = new ArrayList<>();
            for (Activity activity : activities) {
                ActivityDTO dto = new ActivityDTO();
                dto.setId(activity.getId());
                dto.setName(activity.getActivityName());
                dto.setStartTime(activity.getStartTime());
                dto.setEndTime(activity.getEndTime());
                dto.setDetails(activity.getDetails());
                dto.setOrganizer(activity.getOrganizer());
                dto.setCredit(null);
                dto.setType(activity.getActivityType());
                dto.setLevel(activity.getLevel());
                dto.setApplicationMethod(activity.getApplicationMethod());
                dto.setApplicationDeadline(activity.getApplicationDeadline());
                dto.setParticipationRequirements(activity.getParticipationRequirements());
                activityDTOs.add(dto);
            }
            return ResponseVO.success(activityDTOs);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.error(e.getMessage());
        }
    }

    /**
     * 获取校级活动
     * @return 响应结果，包含活动列表
     */
    @GetMapping("/school")
    public ResponseVO getSchoolActivities() {
        try {
            List<Activity> activities = activityService.getSchoolActivities();
            List<ActivityDTO> activityDTOs = new ArrayList<>();
            for (Activity activity : activities) {
                ActivityDTO dto = new ActivityDTO();
                dto.setId(activity.getId());
                dto.setName(activity.getActivityName());
                dto.setStartTime(activity.getStartTime());
                dto.setEndTime(activity.getEndTime());
                dto.setDetails(activity.getDetails());
                dto.setOrganizer(activity.getOrganizer());
                dto.setCredit(null);
                dto.setType(activity.getActivityType());
                dto.setLevel(activity.getLevel());
                dto.setApplicationMethod(activity.getApplicationMethod());
                dto.setApplicationDeadline(activity.getApplicationDeadline());
                dto.setParticipationRequirements(activity.getParticipationRequirements());
                activityDTOs.add(dto);
            }
            return ResponseVO.success(activityDTOs);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.error(e.getMessage());
        }
    }

    /**
     * 查询活动
     * @param conditions 查询条件
     * @return 响应结果，包含活动列表
     */
    @PostMapping("/query")
    public ResponseVO queryActivities(@RequestBody Map<String, Object> conditions) {
        List<Activity> activities = activityService.queryActivities(conditions);
        return ResponseVO.success(activities);
    }

    /**
     * 导入活动参与者
     * @param file Excel文件
     * @param activityId 活动ID
     * @return 响应结果
     */
    @PostMapping("/import/{activityId}")
    public ResponseVO importParticipants(@RequestParam MultipartFile file, @PathVariable Long activityId) {
        try {
            // 权限检查：只有管理员可以导入
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (!(principal instanceof User)) {
                return ResponseVO.error("未授权访问");
            }
            User user = (User) principal;
            
            if (!"school".equals(user.getRole())) {
                return ResponseVO.error("只有管理员可以导入活动参与者");
            }
            
            activityService.importParticipants(file, activityId);
            return ResponseVO.success();
        } catch (Exception e) {
            return ResponseVO.error("导入失败: " + e.getMessage());
        }
    }

    /**
     * 批量导入活动
     * @param file Excel文件
     * @return 响应结果
     */
    @PostMapping("/import-activities")
    public ResponseVO importActivities(@RequestParam MultipartFile file) {
        try {
            // 权限检查：只有管理员可以导入
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (!(principal instanceof User)) {
                return ResponseVO.error("未授权访问");
            }
            User user = (User) principal;
            
            if (!"school".equals(user.getRole())) {
                return ResponseVO.error("只有管理员可以批量导入活动");
            }
            
            boolean result = activityService.importActivities(file);
            if (result) {
                return ResponseVO.success();
            } else {
                return ResponseVO.error("导入失败");
            }
        } catch (Exception e) {
            return ResponseVO.error("导入失败: " + e.getMessage());
        }
    }

    /**
     * 批量导入活动证明
     * @param activityFile 活动Excel文件
     * @param participantFile 参与者Excel文件
     * @return 响应结果
     */
    @PostMapping("/import-proof")
    public ResponseVO importActivityProof(@RequestParam("activityFile") MultipartFile activityFile, @RequestParam("participantFile") MultipartFile participantFile) {
        try {
            // 权限检查：只有管理员可以导入
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (!(principal instanceof User)) {
                return ResponseVO.error("未授权访问");
            }
            User user = (User) principal;
            
            if (!"school".equals(user.getRole())) {
                return ResponseVO.error("只有管理员可以导入活动证明");
            }
            
            boolean result = activityService.importActivityProof(activityFile, participantFile);
            if (result) {
                return ResponseVO.success();
            } else {
                return ResponseVO.error("导入失败");
            }
        } catch (Exception e) {
            return ResponseVO.error("导入失败: " + e.getMessage());
        }
    }

    /**
     * 刷新活动缓存
     * @return 响应结果
     */
    @PostMapping("/refresh")
    public ResponseVO refreshCache() {
        try {
            // 权限检查：只有管理员可以刷新缓存
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (!(principal instanceof User)) {
                return ResponseVO.error("未授权访问");
            }
            User user = (User) principal;
            
            if (!"school".equals(user.getRole())) {
                return ResponseVO.error("只有管理员可以刷新活动缓存");
            }
            
            activityService.refreshActivityCache();
            return ResponseVO.success();
        } catch (Exception e) {
            return ResponseVO.error("缓存刷新失败: " + e.getMessage());
        }
    }
    
    /**
     * 辅导员获取当前学院的活动列表
     * @return 响应结果，包含活动列表
     */
    @GetMapping("/counselor/college")
    public ResponseVO getCounselorCollegeActivities() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        
        // 权限检查
        if (!"college".equals(user.getRole())) {
            return ResponseVO.error("只有辅导员可以访问此接口");
        }
        
        try {
            Long collegeId = user.getCollegeId();
            List<Activity> activities = activityService.getCollegeActivities(collegeId);
            List<ActivityDTO> activityDTOs = new ArrayList<>();
            for (Activity activity : activities) {
                ActivityDTO dto = new ActivityDTO();
                dto.setId(activity.getId());
                dto.setName(activity.getActivityName());
                dto.setStartTime(activity.getStartTime());
                dto.setEndTime(activity.getEndTime());
                dto.setDetails(activity.getDetails());
                dto.setOrganizer(activity.getOrganizer());
                dto.setCredit(null);
                dto.setType(activity.getActivityType());
                dto.setLevel(activity.getLevel());
                dto.setApplicationMethod(activity.getApplicationMethod());
                dto.setApplicationDeadline(activity.getApplicationDeadline());
                dto.setParticipationRequirements(activity.getParticipationRequirements());
                activityDTOs.add(dto);
            }
            return ResponseVO.success(activityDTOs);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.error(e.getMessage());
        }
    }
    
    /**
     * 管理员获取校级活动列表
     * @param pageNum 当前页码
     * @param pageSize 每页大小
     * @return 响应结果，包含活动列表
     */
    @GetMapping("/admin/list")
    public ResponseVO getAdminActivityList(@RequestParam(required = false, defaultValue = "1") Integer pageNum, 
                                         @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        
        // 权限检查
        if (!"school".equals(user.getRole())) {
            return ResponseVO.error("只有管理员可以访问此接口");
        }
        
        try {
            List<Activity> activities = activityService.getSchoolActivities();
            List<ActivityDTO> activityDTOs = new ArrayList<>();
            for (Activity activity : activities) {
                ActivityDTO dto = new ActivityDTO();
                dto.setId(activity.getId());
                dto.setName(activity.getActivityName());
                dto.setStartTime(activity.getStartTime());
                dto.setEndTime(activity.getEndTime());
                dto.setDetails(activity.getDetails());
                dto.setOrganizer(activity.getOrganizer());
                dto.setCredit(null);
                dto.setType(activity.getActivityType());
                dto.setLevel(activity.getLevel());
                dto.setApplicationMethod(activity.getApplicationMethod());
                dto.setApplicationDeadline(activity.getApplicationDeadline());
                dto.setParticipationRequirements(activity.getParticipationRequirements());
                activityDTOs.add(dto);
            }
            return ResponseVO.success(activityDTOs);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.error(e.getMessage());
        }
    }
    
    /**
     * 管理员新增校级活动
     * @param activity 活动对象
     * @return 响应结果
     */
    @PostMapping("/admin/create")
    public ResponseVO adminCreateActivity(@RequestBody Activity activity) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }

        User user = (User) principal;

        // 权限检查
        if (!"school".equals(user.getRole())) {
            return ResponseVO.error("只有管理员可以访问此接口");
        }

        // 自动设置活动级别为校级
        activity.setLevel("校级");

        // 自动填充主办方为学院名称
        if (activity.getCollegeId() != null) {
            com.daiwenhao.innovationcreditbackend.entity.College college = collegeService.getById(activity.getCollegeId());
            if (college != null) {
                activity.setOrganizer(college.getName());
            }
        }

        // 验证必填字段
        try {
            validateActivityCreate(activity, user);
        } catch (Exception e) {
            return ResponseVO.error(e.getMessage());
        }

        boolean result = activityService.save(activity);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("保存失败");
        }
    }
    
    /**
     * 管理员修改校级活动
     * @param activity 活动对象
     * @return 响应结果
     */
    @PutMapping("/admin/update")
    public ResponseVO adminUpdateActivity(@RequestBody Activity activity) {
        Long id = activity.getId();
        if (id == null) {
            return ResponseVO.error("活动ID不能为空");
        }

        // 验证活动是否存在
        Activity existingActivity = activityService.getById(id);
        if (existingActivity == null) {
            return ResponseVO.error("活动不存在");
        }

        // 验证活动级别是否为校级
        if (!"校级".equals(existingActivity.getLevel())) {
            return ResponseVO.error("只能修改校级活动");
        }

        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }

        User user = (User) principal;

        // 权限检查
        if (!"school".equals(user.getRole())) {
            return ResponseVO.error("只有管理员可以访问此接口");
        }

        // 保持活动级别为校级
        activity.setLevel("校级");

        // 自动填充主办方为学院名称
        if (activity.getCollegeId() != null) {
            com.daiwenhao.innovationcreditbackend.entity.College college = collegeService.getById(activity.getCollegeId());
            if (college != null) {
                activity.setOrganizer(college.getName());
            }
        }

        // 验证必填字段
        try {
            validateActivityUpdate(activity);
        } catch (Exception e) {
            return ResponseVO.error(e.getMessage());
        }

        boolean result = activityService.updateById(activity);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("更新失败");
        }
    }
    
    /**
     * 管理员删除校级活动
     * @param id 活动ID
     * @return 响应结果
     */
    @DeleteMapping("/admin/delete/{id}")
    public ResponseVO adminDeleteActivity(@PathVariable Long id) {
        // 验证活动是否存在
        Activity existingActivity = activityService.getById(id);
        if (existingActivity == null) {
            return ResponseVO.error("活动不存在");
        }
        
        // 验证活动级别是否为校级
        if (!"校级".equals(existingActivity.getLevel())) {
            return ResponseVO.error("只能删除校级活动");
        }
        
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        
        // 权限检查
        if (!"school".equals(user.getRole())) {
            return ResponseVO.error("只有管理员可以访问此接口");
        }
        
        boolean result = activityService.removeById(id);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("删除失败");
        }
    }
    
    /**
     * 管理员获取所有活动列表（用于导入参与者）
     * @return 响应结果，包含活动列表
     */
    @GetMapping("/admin/all")
    public ResponseVO getAllActivities() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        
        // 权限检查
        if (!"school".equals(user.getRole())) {
            return ResponseVO.error("只有管理员可以访问此接口");
        }
        
        try {
            List<Activity> activities = activityService.list();
            List<ActivityDTO> activityDTOs = new ArrayList<>();
            for (Activity activity : activities) {
                ActivityDTO dto = new ActivityDTO();
                dto.setId(activity.getId());
                dto.setName(activity.getActivityName());
                dto.setCredit(null);
                dto.setType(activity.getActivityType());
                dto.setLevel(activity.getLevel());
                dto.setCollegeId(activity.getCollegeId());
                dto.setOrganizer(activity.getOrganizer());
                activityDTOs.add(dto);
            }
            return ResponseVO.success(activityDTOs);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.error(e.getMessage());
        }
    }
    
    /**
     * 管理员获取学生列表（用于选择参与者）
     * @param keyword 搜索关键词（可选）
     * @return 响应结果，包含学生列表
     */
    @GetMapping("/admin/students")
    public ResponseVO getStudentsForImport(@RequestParam(required = false) String keyword) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        
        // 权限检查
        if (!"school".equals(user.getRole())) {
            return ResponseVO.error("只有管理员可以访问此接口");
        }
        
        try {
            List<Student> students;
            if (keyword != null && !keyword.isEmpty()) {
                students = studentService.searchStudents(keyword);
            } else {
                students = studentService.list();
            }
            return ResponseVO.success(students);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.error(e.getMessage());
        }
    }
    
    /**
     * 管理员按班级获取学生列表
     * @return 响应结果，包含按班级分组的学生列表
     */
    @GetMapping("/admin/students-by-class")
    public ResponseVO getStudentsByClass() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        
        // 权限检查
        if (!"school".equals(user.getRole())) {
            return ResponseVO.error("只有管理员可以访问此接口");
        }
        
        try {
            Map<String, List<Student>> studentsByClass = studentService.getStudentsByClass();
            return ResponseVO.success(studentsByClass);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.error(e.getMessage());
        }
    }
    
    /**
     * 批量导入学校内部活动参与者
     * @param file Excel文件
     * @return 响应结果
     */
    @PostMapping("/admin/import-internal-participants")
    public ResponseVO importInternalParticipants(@RequestParam MultipartFile file) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        
        // 权限检查
        if (!"school".equals(user.getRole())) {
            return ResponseVO.error("只有管理员可以访问此接口");
        }
        
        try {
            Map<String, Object> result = activityService.importInternalActivityParticipants(file);
            return ResponseVO.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.error("导入失败: " + e.getMessage());
        }
    }
}


/**
 * 学生搜索控制器
 * 负责处理学生搜索相关的HTTP请求
 */
@RestController
@RequestMapping("/student")
class StudentSearchController {
    
    @Resource
    private StudentService studentService;
    
    /**
     * 根据学号/姓名/学院等关键词模糊搜索学生
     * @param keyword 搜索关键词
     * @return 响应结果，包含学生列表
     */
    @GetMapping("/search")
    public ResponseVO searchStudents(@RequestParam String keyword) {
        List<Student> students = studentService.searchStudents(keyword);
        return ResponseVO.success(students);
    }
}
