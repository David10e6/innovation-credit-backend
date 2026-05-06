package com.daiwenhao.innovationcreditbackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.daiwenhao.innovationcreditbackend.dao.ActivityMapper;
import com.daiwenhao.innovationcreditbackend.dao.ActivityParticipantMapper;
import com.daiwenhao.innovationcreditbackend.entity.Activity;
import com.daiwenhao.innovationcreditbackend.entity.ActivityParticipant;
import com.daiwenhao.innovationcreditbackend.service.ActivityService;
import com.daiwenhao.innovationcreditbackend.utils.ExcelUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 活动服务实现类
 * 负责处理活动相关的业务逻辑，包括活动的创建、更新、删除、发布、查询等操作
 */
@Service
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements ActivityService {

    @Resource
    private ActivityParticipantMapper activityParticipantMapper;

    @Resource
    private com.daiwenhao.innovationcreditbackend.service.ActivityParticipantService activityParticipantService;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    
    @Resource
    private com.daiwenhao.innovationcreditbackend.service.StudentService studentService;

    @Resource
    private com.daiwenhao.innovationcreditbackend.service.CreditRuleService creditRuleService;

    private static final String ACTIVITY_KEY_PREFIX = "activity:";
    private static final String STUDENT_ACTIVITY_KEY_PREFIX = "student:activity:";
    private static final String COLLEGE_ACTIVITY_KEY_PREFIX = "college:activity:";

    /**
     * 保存活动及其参与者
     * @param activity 活动对象
     * @param participants 参与者列表
     * @return 是否保存成功
     */
    @Override
    @Transactional
    public boolean saveActivityWithParticipants(Activity activity, List<ActivityParticipant> participants) {
        // 数据校验
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("活动名称", activity.getName());
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("活动类型", activity.getType());
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("活动级别", activity.getLevel());
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("主办方", activity.getOrganizer());
        com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateActivityTime(activity.getStartTime(), activity.getEndTime());

        boolean result = save(activity);
        if (result && participants != null && !participants.isEmpty()) {
            for (ActivityParticipant participant : participants) {
                com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateStudentId(participant.getStudentId());
                com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("学生姓名", participant.getStudentName());
                com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("获奖名次", participant.getRankName());
                
                participant.setActivityId(activity.getId());
                // 补充活动相关信息
                participant.setActivityName(activity.getName());
                participant.setActivityType(activity.getType());
                participant.setActivityLevel(activity.getLevel());
                
                // 根据学分规则计算最终学分
                com.daiwenhao.innovationcreditbackend.entity.CreditRule creditRule = 
                    creditRuleService.getCreditRule(activity.getType(), activity.getLevel(), participant.getRankName());
                if (creditRule != null) {
                    double studentCredit = creditRule.getCredit();
                    participant.setFinalCredit(studentCredit);
                    
                    // 更新学生表total_credit字段
                    String studentId = participant.getStudentId();
                    com.daiwenhao.innovationcreditbackend.entity.Student student = studentService.getByStudentId(studentId);
                    if (student != null) {
                        double currentTotalCredit = student.getTotalCredit() != null ? student.getTotalCredit() : 0.0;
                        double newTotalCredit = currentTotalCredit + studentCredit;
                        student.setTotalCredit(newTotalCredit);
                        studentService.updateById(student);
                    }
                } else {
                    participant.setFinalCredit(0.0);
                }
                
                activityParticipantMapper.insert(participant);
            }
            refreshActivityCache();
        }
        return result;
    }

    /**
     * 发布活动
     * @param id 活动ID
     * @return 是否发布成功
     */
    @Override
    public boolean publishActivity(Long id) {
        Activity activity = getById(id);
        if (activity != null) {
            activity.setPublishStatus(1); // 1-已发布
            boolean result = updateById(activity);
            if (result) {
                refreshActivityCache();
            }
            return result;
        }
        return false;
    }

    /**
     * 下架活动
     * @param id 活动ID
     * @return 是否下架成功
     */
    @Override
    public boolean offlineActivity(Long id) {
        Activity activity = getById(id);
        if (activity != null) {
            activity.setPublishStatus(2); // 2-已下架
            boolean result = updateById(activity);
            if (result) {
                refreshActivityCache();
            }
            return result;
        }
        return false;
    }

    /**
     * 获取学生可申请的活动
     * @param studentId 学生ID
     * @return 活动列表
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<Activity> getStudentActivities(String studentId) {
        List<Activity> activities = null;
        try {
            String key = STUDENT_ACTIVITY_KEY_PREFIX + studentId;
            activities = (List<Activity>) redisTemplate.opsForValue().get(key);
            if (activities == null) {
                // 使用BaseMapper的selectList方法查询
                com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ActivityParticipant> wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
                wrapper.eq("student_id", studentId);
                List<ActivityParticipant> participants = activityParticipantMapper.selectList(wrapper);
                activities = new ArrayList<>();
                for (ActivityParticipant participant : participants) {
                    Activity activity = getById(participant.getActivityId());
                    if (activity != null && activity.getEntryStatus() == 1) {
                        activities.add(activity);
                    }
                }
                redisTemplate.opsForValue().set(key, activities);
            }
        } catch (Exception e) {
            // Redis连接失败，直接从数据库查询
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ActivityParticipant> wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
            wrapper.eq("student_id", studentId);
            List<ActivityParticipant> participants = activityParticipantMapper.selectList(wrapper);
            activities = new ArrayList<>();
            for (ActivityParticipant participant : participants) {
                Activity activity = getById(participant.getActivityId());
                if (activity != null && activity.getEntryStatus() == 1) {
                    activities.add(activity);
                }
            }
        }
        return activities;
    }

    /**
     * 获取学院活动
     * @param collegeId 学院ID
     * @return 活动列表
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<Activity> getCollegeActivities(Long collegeId) {
        List<Activity> activities = null;
        try {
            String key = COLLEGE_ACTIVITY_KEY_PREFIX + collegeId;
            activities = (List<Activity>) redisTemplate.opsForValue().get(key);
            if (activities == null) {
                QueryWrapper<Activity> wrapper = new QueryWrapper<>();
                wrapper.eq("college_id", collegeId);
                wrapper.eq("level", "院级");
                activities = baseMapper.selectList(wrapper);
                redisTemplate.opsForValue().set(key, activities);
            }
        } catch (Exception e) {
            // Redis连接失败，直接从数据库查询
            QueryWrapper<Activity> wrapper = new QueryWrapper<>();
            wrapper.eq("college_id", collegeId);
            wrapper.eq("level", "院级");
            activities = baseMapper.selectList(wrapper);
        }
        return activities;
    }

    /**
     * 获取校级活动
     * @return 活动列表
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<Activity> getSchoolActivities() {
        List<Activity> activities = null;
        try {
            String key = ACTIVITY_KEY_PREFIX + "school";
            activities = (List<Activity>) redisTemplate.opsForValue().get(key);
            if (activities == null) {
                QueryWrapper<Activity> wrapper = new QueryWrapper<>();
                wrapper.eq("level", "校级");
                activities = baseMapper.selectList(wrapper);
                redisTemplate.opsForValue().set(key, activities);
            }
        } catch (Exception e) {
            // Redis连接失败，直接从数据库查询
            QueryWrapper<Activity> wrapper = new QueryWrapper<>();
            wrapper.eq("level", "校级");
            activities = baseMapper.selectList(wrapper);
        }
        return activities;
    }

    /**
     * 查询活动
     * @param conditions 查询条件
     * @return 活动列表
     */
    @Override
    public List<Activity> queryActivities(Map<String, Object> conditions) {
        QueryWrapper<Activity> wrapper = new QueryWrapper<>();
        
        if (conditions.containsKey("name")) {
            wrapper.like("name", conditions.get("name"));
        }
        if (conditions.containsKey("type")) {
            wrapper.eq("type", conditions.get("type"));
        }
        if (conditions.containsKey("level")) {
            wrapper.eq("level", conditions.get("level"));
        }
        if (conditions.containsKey("collegeId")) {
            wrapper.eq("college_id", conditions.get("collegeId"));
        }
        if (conditions.containsKey("publishStatus")) {
            wrapper.eq("publish_status", conditions.get("publishStatus"));
        }
        if (conditions.containsKey("entryStatus")) {
            wrapper.eq("entry_status", conditions.get("entryStatus"));
        }
        
        return baseMapper.selectList(wrapper);
    }

    /**
     * 导入活动参与者
     * @param file Excel文件
     * @param activityId 活动ID
     */
    @Override
    @Transactional
    public void importParticipants(MultipartFile file, Long activityId) {
        try (InputStream inputStream = file.getInputStream()) {
            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);
            
            // 获取活动信息
            Activity activity = getById(activityId);
            if (activity == null) {
                throw new RuntimeException("活动不存在");
            }
            System.out.println("【调试】活动ID: " + activityId + ", 活动名称: " + activity.getName());
            
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    int lineNum = i + 1;
                    
                    // 读取5列数据：0: student_id, 1: name, 2: rank_name, 3: class_name, 4: college_id
                    
                    // 读取学号（第0列）
                    String studentId = readCellAsString(row, 0);
                    if (studentId == null || studentId.trim().isEmpty()) {
                        throw new RuntimeException("第 " + lineNum + " 行：学生学号不能为空");
                    }
                    studentId = studentId.trim();
                    
                    // 检查学生是否已经参与该活动
                    if (activityParticipantService.existsByActivityIdAndStudentId(activityId, studentId)) {
                        // 跳过已存在的参与者
                        continue;
                    }
                    
                    // 从student表查询完整学生信息
                    com.daiwenhao.innovationcreditbackend.entity.Student student = studentService.getByStudentId(studentId);
                    if (student == null) {
                        throw new RuntimeException("第 " + lineNum + " 行：学生 " + studentId + " 在系统中不存在");
                    }
                    
                    ActivityParticipant participant = new ActivityParticipant();
                    participant.setActivityId(activityId);
                    participant.setStudentId(studentId);
                    
                    // 读取学生姓名（第1列）
                    String studentName = readCellAsString(row, 1);
                    if (studentName != null && !studentName.trim().isEmpty()) {
                        participant.setStudentName(studentName.trim());
                    } else {
                        participant.setStudentName(student.getName());
                    }
                    
                    // 读取获奖名次（第2列）
                    String rankName = readCellAsString(row, 2);
                    if (rankName == null || rankName.trim().isEmpty()) {
                        throw new RuntimeException("第 " + lineNum + " 行：获奖名次不能为空");
                    }
                    participant.setRankName(rankName.trim());
                    
                    // 读取班级（第3列）
                    String className = readCellAsString(row, 3);
                    if (className != null && !className.trim().isEmpty()) {
                        participant.setClassName(className.trim());
                    } else {
                        participant.setClassName(student.getClassName());
                    }
                    
                    // 读取学院ID（第4列）
                    Long collegeId = readCellAsLong(row, 4);
                    if (collegeId != null) {
                        participant.setCollegeId(collegeId);
                    } else {
                        participant.setCollegeId(student.getCollegeId());
                    }
                    
                    // 确保必填字段有值
                    if (participant.getStudentName() == null || participant.getStudentName().isEmpty()) {
                        throw new RuntimeException("第 " + lineNum + " 行：学生姓名不能为空");
                    }
                    if (participant.getClassName() == null || participant.getClassName().isEmpty()) {
                        throw new RuntimeException("第 " + lineNum + " 行：学生班级不能为空");
                    }
                    if (participant.getCollegeId() == null) {
                        throw new RuntimeException("第 " + lineNum + " 行：学生学院不能为空");
                    }
                    
                    // 补充活动相关信息
                    participant.setActivityName(activity.getName());
                    participant.setActivityType(activity.getType());
                    participant.setActivityLevel(activity.getLevel());
                    
                    // 根据学分规则计算最终学分
                    com.daiwenhao.innovationcreditbackend.entity.CreditRule creditRule = 
                        creditRuleService.getCreditRule(activity.getType(), activity.getLevel(), rankName.trim());
                    if (creditRule != null) {
                        double studentCredit = creditRule.getCredit();
                        participant.setFinalCredit(studentCredit);
                        
                        // 更新学生表total_credit字段
                        System.out.println("【调试】学生 " + studentId + " 获得学分: " + studentCredit);
                        double currentTotalCredit = student.getTotalCredit() != null ? student.getTotalCredit() : 0.0;
                        double newTotalCredit = currentTotalCredit + studentCredit;
                        student.setTotalCredit(newTotalCredit);
                        studentService.updateById(student);
                    } else {
                        participant.setFinalCredit(0.0);
                        System.out.println("【调试】未找到对应的学分规则，学生 " + studentId + " 获得0学分");
                    }
                    
                    activityParticipantMapper.insert(participant);
                }
            }
            
            refreshActivityCache();
        } catch (IOException e) {
            throw new RuntimeException("Excel导入失败", e);
        }
    }

    /**
     * 可靠地读取单元格为字符串
     */
    private String readCellAsString(Row row, int cellIndex) {
        if (row == null) {
            return null;
        }
        org.apache.poi.ss.usermodel.Cell cell = row.getCell(cellIndex);
        if (cell == null) {
            return null;
        }
        
        try {
            switch (cell.getCellType()) {
                case STRING:
                    return cell.getStringCellValue();
                case NUMERIC:
                    if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
                        return null;
                    } else {
                        double num = cell.getNumericCellValue();
                        long longVal = (long) num;
                        if (longVal == num) {
                            return String.valueOf(longVal);
                        } else {
                            return String.valueOf(num);
                        }
                    }
                case BOOLEAN:
                    return String.valueOf(cell.getBooleanCellValue());
                case FORMULA:
                    try {
                        double num = cell.getNumericCellValue();
                        long longVal = (long) num;
                        if (longVal == num) {
                            return String.valueOf(longVal);
                        } else {
                            return String.valueOf(num);
                        }
                    } catch (Exception e) {
                        try {
                            return cell.getStringCellValue();
                        } catch (Exception e2) {
                            return null;
                        }
                    }
                case BLANK:
                case _NONE:
                case ERROR:
                default:
                    return null;
            }
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 可靠地读取单元格为Long
     */
    private Long readCellAsLong(Row row, int cellIndex) {
        if (row == null) {
            return null;
        }
        org.apache.poi.ss.usermodel.Cell cell = row.getCell(cellIndex);
        if (cell == null) {
            return null;
        }
        
        try {
            switch (cell.getCellType()) {
                case NUMERIC:
                    return (long) cell.getNumericCellValue();
                case STRING:
                    String str = cell.getStringCellValue().trim();
                    if (str.isEmpty()) {
                        return null;
                    }
                    try {
                        return Long.parseLong(str);
                    } catch (NumberFormatException e) {
                        return null;
                    }
                case BOOLEAN:
                    return cell.getBooleanCellValue() ? 1L : 0L;
                case FORMULA:
                    try {
                        return (long) cell.getNumericCellValue();
                    } catch (Exception e) {
                        try {
                            String formulaStr = cell.getStringCellValue().trim();
                            if (!formulaStr.isEmpty()) {
                                return Long.parseLong(formulaStr);
                            }
                        } catch (Exception e2) {
                            // 继续
                        }
                        return null;
                    }
                case BLANK:
                case _NONE:
                case ERROR:
                default:
                    return null;
            }
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 批量导入活动
     * @param file Excel文件
     * @return 导入结果
     */
    @Override
    @Transactional
    public boolean importActivities(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            List<Activity> activities = com.daiwenhao.innovationcreditbackend.utils.ExcelUtils.parseActivityExcel(inputStream);
            for (Activity activity : activities) {
                // 数据校验
                com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("活动名称", activity.getName());
                com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("活动类型", activity.getType());
                com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("活动级别", activity.getLevel());
                com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("主办方", activity.getOrganizer());
                com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateActivityTime(activity.getStartTime(), activity.getEndTime());
                
                save(activity);
            }
            refreshActivityCache();
            return true;
        } catch (Exception e) {
            throw new RuntimeException("活动导入失败", e);
        }
    }

    /**
     * 批量导入活动证明（同时导入活动和参与者）
     * @param activityFile 活动Excel文件
     * @param participantFile 参与者Excel文件
     * @return 导入结果
     */
    @Override
    @Transactional
    public boolean importActivityProof(MultipartFile activityFile, MultipartFile participantFile) {
        try {
            // 1. 导入活动
            List<Activity> activities = com.daiwenhao.innovationcreditbackend.utils.ExcelUtils.parseActivityExcel(activityFile.getInputStream());
            if (activities.isEmpty()) {
                throw new RuntimeException("活动Excel文件为空");
            }
            
            // 假设一个Excel文件只导入一个活动
            Activity activity = activities.get(0);
            // 数据校验
            com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("活动名称", activity.getName());
            com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("活动类型", activity.getType());
            com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("活动级别", activity.getLevel());
            com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("主办方", activity.getOrganizer());
            com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateActivityTime(activity.getStartTime(), activity.getEndTime());
            
            save(activity);
            
            // 2. 导入参与者
            List<ActivityParticipant> participants = com.daiwenhao.innovationcreditbackend.utils.ExcelUtils.parseActivityParticipantExcel(participantFile.getInputStream(), activity.getId());
            for (ActivityParticipant participant : participants) {
                com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateStudentId(participant.getStudentId());
                com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("学生姓名", participant.getStudentName());
                com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateRequired("获奖名次", participant.getRankName());
                
                // 补充活动相关信息
                participant.setActivityName(activity.getName());
                participant.setActivityType(activity.getType());
                participant.setActivityLevel(activity.getLevel());
                
                // 根据学分规则计算最终学分
                com.daiwenhao.innovationcreditbackend.entity.CreditRule creditRule = 
                    creditRuleService.getCreditRule(activity.getType(), activity.getLevel(), participant.getRankName());
                if (creditRule != null) {
                    double studentCredit = creditRule.getCredit();
                    participant.setFinalCredit(studentCredit);
                    
                    // 更新学生表total_credit字段
                    String studentId = participant.getStudentId();
                    com.daiwenhao.innovationcreditbackend.entity.Student student = studentService.getByStudentId(studentId);
                    if (student != null) {
                        double currentTotalCredit = student.getTotalCredit() != null ? student.getTotalCredit() : 0.0;
                        double newTotalCredit = currentTotalCredit + studentCredit;
                        student.setTotalCredit(newTotalCredit);
                        studentService.updateById(student);
                    }
                } else {
                    participant.setFinalCredit(0.0);
                }
                
                activityParticipantMapper.insert(participant);
            }
            
            // 3. 更新活动状态为已录入
            activity.setEntryStatus(1);
            updateById(activity);
            
            refreshActivityCache();
            return true;
        } catch (Exception e) {
            throw new RuntimeException("活动证明导入失败", e);
        }
    }

    /**
     * 刷新活动缓存
     */
    @Override
    public void refreshActivityCache() {
        try {
            List<Activity> activities = baseMapper.selectList(null);
            redisTemplate.opsForValue().set(ACTIVITY_KEY_PREFIX + "all", activities);

            QueryWrapper<Activity> schoolWrapper = new QueryWrapper<>();
            schoolWrapper.eq("level", "校级");
            List<Activity> schoolActivities = baseMapper.selectList(schoolWrapper);
            redisTemplate.opsForValue().set(ACTIVITY_KEY_PREFIX + "school", schoolActivities);

            QueryWrapper<Activity> collegeWrapper = new QueryWrapper<>();
            collegeWrapper.select("distinct college_id");
            List<Activity> collegeActivities = baseMapper.selectList(collegeWrapper);
            for (Activity activity : collegeActivities) {
                if (activity.getCollegeId() != null) {
                    List<Activity> collegeList = getCollegeActivitiesFromDb(activity.getCollegeId());
                    redisTemplate.opsForValue().set(COLLEGE_ACTIVITY_KEY_PREFIX + activity.getCollegeId(), collegeList);
                }
            }
        } catch (Exception e) {
            // 缓存刷新失败不影响主业务
        }
    }

    /**
     * 从数据库获取学院活动
     * @param collegeId 学院ID
     * @return 活动列表
     */
    private List<Activity> getCollegeActivitiesFromDb(Long collegeId) {
        QueryWrapper<Activity> wrapper = new QueryWrapper<>();
        wrapper.eq("college_id", collegeId);
        wrapper.eq("level", "院级");
        return baseMapper.selectList(wrapper);
    }

    /**
     * 保存活动
     * @param entity 活动对象
     * @return 是否保存成功
     */
    @Override
    public boolean save(Activity entity) {
        boolean result = super.save(entity);
        if (result) {
            try {
                refreshActivityCache();
            } catch (Exception e) {
                // 缓存刷新失败不影响保存结果
                e.printStackTrace();
            }
        }
        return result;
    }

    /**
     * 更新活动
     * @param entity 活动对象
     * @return 是否更新成功
     */
    @Override
    public boolean updateById(Activity entity) {
        boolean result = super.updateById(entity);
        if (result) {
            try {
                refreshActivityCache();
            } catch (Exception e) {
                // 缓存刷新失败不影响更新结果
                e.printStackTrace();
            }
        }
        return result;
    }

    /**
     * 删除活动
     * @param id 活动ID
     * @return 是否删除成功
     */
    @Override
    @Transactional
    public boolean removeById(Serializable id) {
        // 获取活动信息
        Activity activity = getById((Long) id);
        
        // 获取该活动的所有参与者
        QueryWrapper<ActivityParticipant> participantWrapper = new QueryWrapper<>();
        participantWrapper.eq("activity_id", id);
        List<ActivityParticipant> participants = activityParticipantMapper.selectList(participantWrapper);
        
        boolean result = super.removeById(id);
        if (result) {
            try {
                // 更新学生学分 - 使用每个参与者的finalCredit来扣减学分
                for (ActivityParticipant participant : participants) {
                    double creditToRemove = participant.getFinalCredit() != null ? participant.getFinalCredit() : 0.0;
                    if (creditToRemove > 0) {
                        String studentId = participant.getStudentId();
                        com.daiwenhao.innovationcreditbackend.entity.Student student = studentService.getByStudentId(studentId);
                        if (student != null) {
                            double currentTotalCredit = student.getTotalCredit() != null ? student.getTotalCredit() : 0.0;
                            double newTotalCredit = Math.max(0, currentTotalCredit - creditToRemove);
                            student.setTotalCredit(newTotalCredit);
                            studentService.updateById(student);
                        }
                    }
                }
                
                // 删除相关的参与人员记录
                activityParticipantMapper.delete(participantWrapper);
                
                refreshActivityCache();
            } catch (Exception e) {
                // 缓存刷新失败不影响删除结果
                e.printStackTrace();
            }
        }
        return result;
    }
    
    /**
     * 批量添加参与者
     * @param activityId 活动ID
     * @param studentIds 学生ID列表
     * @return 添加是否成功
     */
    @Override
    @Transactional
    public boolean addParticipants(Long activityId, List<String> studentIds) {
        // 验证活动是否存在
        Activity activity = getById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        
        // 验证学生ID列表是否为空
        if (studentIds == null || studentIds.isEmpty()) {
            throw new RuntimeException("学生ID列表不能为空");
        }
        
        System.out.println("【调试】手动添加参与者 - 活动ID: " + activityId + ", 活动名称: " + activity.getName() + ", 学生数: " + studentIds.size());
        
        // 批量添加参与者 - 默认名次为"参与奖"
        for (String studentId : studentIds) {
            // 验证学生ID是否有效
            com.daiwenhao.innovationcreditbackend.utils.ValidationUtils.validateStudentId(studentId);
            
            // 检查是否已经存在
            QueryWrapper<ActivityParticipant> wrapper = new QueryWrapper<>();
            wrapper.eq("activity_id", activityId);
            wrapper.eq("student_id", studentId);
            if (activityParticipantMapper.selectOne(wrapper) == null) {
                // 查询学生信息
                com.daiwenhao.innovationcreditbackend.entity.Student student = studentService.getByStudentId(studentId);
                if (student != null) {
                    ActivityParticipant participant = new ActivityParticipant();
                    participant.setActivityId(activityId);
                    participant.setStudentId(studentId);
                    participant.setStudentName(student.getName());
                    participant.setClassName(student.getClassName());
                    participant.setCollegeId(student.getCollegeId());
                    participant.setActivityName(activity.getName());
                    participant.setActivityType(activity.getType());
                    participant.setActivityLevel(activity.getLevel());
                    participant.setRankName("参与奖");
                    
                    // 根据学分规则计算最终学分
                    com.daiwenhao.innovationcreditbackend.entity.CreditRule creditRule = 
                        creditRuleService.getCreditRule(activity.getType(), activity.getLevel(), "参与奖");
                    double studentCredit = 0.0;
                    if (creditRule != null) {
                        studentCredit = creditRule.getCredit();
                        participant.setFinalCredit(studentCredit);
                    } else {
                        participant.setFinalCredit(0.0);
                    }
                    
                    activityParticipantMapper.insert(participant);
                    
                    // 更新学生学分
                    System.out.println("【调试】手动添加 - 学生 " + studentId + " 参与活动成功，获得学分: " + studentCredit);
                    if (studentCredit > 0) {
                        double currentTotalCredit = student.getTotalCredit() != null ? student.getTotalCredit() : 0.0;
                        double newTotalCredit = currentTotalCredit + studentCredit;
                        System.out.println("【调试】手动添加 - 学生 " + studentId + " 当前学分: " + currentTotalCredit + ", 新学分: " + newTotalCredit);
                        student.setTotalCredit(newTotalCredit);
                        studentService.updateById(student);
                        System.out.println("【调试】手动添加 - 学生 " + studentId + " 学分更新成功！");
                    }
                }
            }
        }
        
        refreshActivityCache();
        return true;
    }
    
    /**
     * 批量移除参与者
     * @param activityId 活动ID
     * @param studentIds 学生ID列表
     * @return 移除是否成功
     */
    @Override
    @Transactional
    public boolean removeParticipants(Long activityId, List<String> studentIds) {
        // 验证活动是否存在
        Activity activity = getById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        
        // 验证学生ID列表是否为空
        if (studentIds == null || studentIds.isEmpty()) {
            throw new RuntimeException("学生ID列表不能为空");
        }
        
        // 批量移除参与者
        for (String studentId : studentIds) {
            // 先查询参与者信息，获取finalCredit
            QueryWrapper<ActivityParticipant> selectWrapper = new QueryWrapper<>();
            selectWrapper.eq("activity_id", activityId);
            selectWrapper.eq("student_id", studentId);
            ActivityParticipant participant = activityParticipantMapper.selectOne(selectWrapper);
            
            // 删除参与者记录
            activityParticipantMapper.delete(selectWrapper);
            
            // 更新学生学分 - 使用该参与者的finalCredit来扣减
            if (participant != null && participant.getFinalCredit() != null && participant.getFinalCredit() > 0) {
                com.daiwenhao.innovationcreditbackend.entity.Student student = studentService.getByStudentId(studentId);
                if (student != null) {
                    double currentTotalCredit = student.getTotalCredit() != null ? student.getTotalCredit() : 0.0;
                    double newTotalCredit = Math.max(0, currentTotalCredit - participant.getFinalCredit());
                    student.setTotalCredit(newTotalCredit);
                    studentService.updateById(student);
                }
            }
        }
        
        refreshActivityCache();
        return true;
    }
    
    /**
     * 查询活动的所有参与者列表
     * @param activityId 活动ID
     * @return 参与者列表
     */
    @Override
    public List<ActivityParticipant> getActivityParticipants(Long activityId) {
        // 验证活动是否存在
        Activity activity = getById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        
        // 查询参与者列表
        QueryWrapper<ActivityParticipant> wrapper = new QueryWrapper<>();
        wrapper.eq("activity_id", activityId);
        return activityParticipantMapper.selectList(wrapper);
    }
    
    /**
     * 批量导入学校内部活动参与者
     * @param file Excel文件
     * @return 导入结果，包含成功和失败的记录数
     */
    @Override
    @Transactional
    public Map<String, Object> importInternalActivityParticipants(MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        List<String> errorMessages = new ArrayList<>();
        
        try (InputStream inputStream = file.getInputStream()) {
            // 解析Excel文件
            Map<Long, List<ActivityParticipant>> activityParticipantsMap = ExcelUtils.parseInternalActivityParticipantsExcel(inputStream);
            
            // 处理每个活动的参与者
            for (Map.Entry<Long, List<ActivityParticipant>> entry : activityParticipantsMap.entrySet()) {
                Long activityId = entry.getKey();
                List<ActivityParticipant> participants = entry.getValue();
                
                // 验证活动是否存在
                Activity activity = getById(activityId);
                if (activity == null) {
                    failCount += participants.size();
                    errorMessages.add("活动ID " + activityId + " 不存在");
                    continue;
                }
                
                // 处理每个参与者
                for (ActivityParticipant participant : participants) {
                    try {
                        // 验证学生ID
                        if (participant.getStudentId() == null || participant.getStudentId().isEmpty()) {
                            failCount++;
                            errorMessages.add("活动ID " + activityId + "：学生学号为空");
                            continue;
                        }
                        
                        // 验证获奖名次
                        if (participant.getRankName() == null || participant.getRankName().isEmpty()) {
                            failCount++;
                            errorMessages.add("活动ID " + activityId + "：获奖名次不能为空");
                            continue;
                        }
                        
                        // 验证学生是否存在
                        com.daiwenhao.innovationcreditbackend.entity.Student student = studentService.getByStudentId(participant.getStudentId());
                        if (student == null) {
                            failCount++;
                            errorMessages.add("活动ID " + activityId + "：学生 " + participant.getStudentId() + " 不存在");
                            continue;
                        }
                        
                        // 检查是否已经存在该参与者
                        QueryWrapper<ActivityParticipant> wrapper = new QueryWrapper<>();
                        wrapper.eq("activity_id", activityId);
                        wrapper.eq("student_id", participant.getStudentId());
                        if (activityParticipantMapper.selectOne(wrapper) != null) {
                            failCount++;
                            errorMessages.add("活动ID " + activityId + "：学生 " + participant.getStudentId() + " 已经是参与者");
                            continue;
                        }
                        
                        // 补充参与者信息
                        participant.setStudentName(student.getName());
                        participant.setClassName(student.getClassName());
                        participant.setCollegeId(student.getCollegeId());
                        participant.setActivityName(activity.getName());
                        participant.setActivityType(activity.getType());
                        participant.setActivityLevel(activity.getLevel());
                        
                        // 根据学分规则计算最终学分
                        com.daiwenhao.innovationcreditbackend.entity.CreditRule creditRule = 
                            creditRuleService.getCreditRule(activity.getType(), activity.getLevel(), participant.getRankName());
                        double studentCredit = 0.0;
                        if (creditRule != null) {
                            studentCredit = creditRule.getCredit();
                            participant.setFinalCredit(studentCredit);
                        } else {
                            participant.setFinalCredit(0.0);
                        }
                        
                        // 插入参与者记录
                        activityParticipantMapper.insert(participant);
                        successCount++;
                        
                        // 更新学生学分
                        if (studentCredit > 0) {
                            double currentTotalCredit = student.getTotalCredit() != null ? student.getTotalCredit() : 0.0;
                            double newTotalCredit = currentTotalCredit + studentCredit;
                            student.setTotalCredit(newTotalCredit);
                            studentService.updateById(student);
                        }
                    } catch (Exception e) {
                        failCount++;
                        errorMessages.add("活动ID " + activityId + "：学生 " + participant.getStudentId() + " 导入失败：" + e.getMessage());
                    }
                }
            }
            
            // 刷新活动缓存
            refreshActivityCache();
            
        } catch (Exception e) {
            throw new RuntimeException("批量导入失败: " + e.getMessage());
        }
        
        // 构建返回结果
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("errorMessages", errorMessages);
        
        return result;
    }

    /**
     * 批量添加参与者（带名次）
     * @param activityId 活动ID
     * @param participants 参与者列表（包含名次）
     * @return 添加是否成功
     */
    @Override
    @Transactional
    public boolean addParticipantsWithRank(Long activityId, List<ActivityParticipant> participants) {
        // 验证活动是否存在
        Activity activity = getById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }

        // 验证参与者列表是否为空
        if (participants == null || participants.isEmpty()) {
            throw new RuntimeException("参与者列表不能为空");
        }

        for (ActivityParticipant participant : participants) {
            // 验证学生ID
            if (participant.getStudentId() == null || participant.getStudentId().isEmpty()) {
                throw new RuntimeException("学生学号不能为空");
            }

            // 验证获奖名次
            if (participant.getRankName() == null || participant.getRankName().isEmpty()) {
                throw new RuntimeException("获奖名次不能为空");
            }

            // 检查是否已经存在该参与者
            QueryWrapper<ActivityParticipant> wrapper = new QueryWrapper<>();
            wrapper.eq("activity_id", activityId);
            wrapper.eq("student_id", participant.getStudentId());
            if (activityParticipantMapper.selectOne(wrapper) != null) {
                throw new RuntimeException("学生 " + participant.getStudentId() + " 已经是参与者");
            }

            // 验证学生是否存在
            com.daiwenhao.innovationcreditbackend.entity.Student student = studentService.getByStudentId(participant.getStudentId());
            if (student == null) {
                throw new RuntimeException("学生 " + participant.getStudentId() + " 不存在");
            }

            // 补充参与者信息
            participant.setActivityId(activityId);
            participant.setStudentName(student.getName());
            participant.setClassName(student.getClassName());
            participant.setCollegeId(student.getCollegeId());
            participant.setActivityName(activity.getName());
            participant.setActivityType(activity.getType());
            participant.setActivityLevel(activity.getLevel());

            // 根据学分规则计算最终学分
            com.daiwenhao.innovationcreditbackend.entity.CreditRule creditRule = 
                creditRuleService.getCreditRule(activity.getType(), activity.getLevel(), participant.getRankName());
            double studentCredit = 0.0;
            if (creditRule != null) {
                studentCredit = creditRule.getCredit();
                participant.setFinalCredit(studentCredit);
            } else {
                participant.setFinalCredit(0.0);
            }

            // 插入参与者记录
            activityParticipantMapper.insert(participant);

            // 更新学生学分
            if (studentCredit > 0) {
                double currentTotalCredit = student.getTotalCredit() != null ? student.getTotalCredit() : 0.0;
                double newTotalCredit = currentTotalCredit + studentCredit;
                student.setTotalCredit(newTotalCredit);
                studentService.updateById(student);
            }
        }

        refreshActivityCache();
        return true;
    }
}
