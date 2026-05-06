package com.daiwenhao.innovationcreditbackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.daiwenhao.innovationcreditbackend.entity.Activity;
import com.daiwenhao.innovationcreditbackend.entity.ActivityParticipant;
import com.daiwenhao.innovationcreditbackend.entity.CreditApplication;
import com.daiwenhao.innovationcreditbackend.entity.Student;
import com.daiwenhao.innovationcreditbackend.entity.dto.*;
import com.daiwenhao.innovationcreditbackend.service.ActivityParticipantService;
import com.daiwenhao.innovationcreditbackend.service.ActivityService;
import com.daiwenhao.innovationcreditbackend.service.CollegeService;
import com.daiwenhao.innovationcreditbackend.service.CreditApplicationService;
import com.daiwenhao.innovationcreditbackend.service.CreditStatsService;
import com.daiwenhao.innovationcreditbackend.service.StudentService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.util.stream.Collectors;
import java.util.*;

@Service
public class CreditStatsServiceImpl implements CreditStatsService {

    @Resource
    private CreditApplicationService creditApplicationService;

    @Resource
    private StudentService studentService;

    @Resource
    private ActivityParticipantService activityParticipantService;

    @Resource
    private CollegeService collegeService;

    @Resource
    private ActivityService activityService;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    private static final String STUDENT_STATS_KEY_PREFIX = "stats:student:";
    private static final String COLLEGE_STATS_KEY_PREFIX = "stats:college:";
    private static final String SCHOOL_STATS_KEY = "stats:school";
    private static final Double REQUIRED_CREDIT = 4.0; // 毕业要求学分

    @Override
    public StudentCreditStatsDTO getStudentCreditStats(String studentId) {
        return calculateStudentStats(studentId);
    }

    @Override
    public CollegeCreditStatsDTO getCollegeCreditStats(Long collegeId) {
        return calculateCollegeStats(collegeId);
    }

    @Override
    public SchoolCreditStatsDTO getSchoolCreditStats() {
        return calculateSchoolStats();
    }

    @Override
    public void refreshStatsCache() {
        // 刷新缓存方法保持不变，但不实际存储到Redis
        // 这样可以在需要时调用以预热数据
        calculateSchoolStats();
        
        List<Student> students = studentService.list();
        Set<Long> collegeIds = new HashSet<>();
        for (Student student : students) {
            if (student.getCollegeId() != null) {
                collegeIds.add(student.getCollegeId());
            }
        }
        for (Long collegeId : collegeIds) {
            calculateCollegeStats(collegeId);
        }
    }
    
    @Override
    public boolean syncStudentCredit(String studentId) {
        try {
            // 计算学生实际学分
            StudentCreditStatsDTO stats = calculateStudentStats(studentId);
            double actualCredit = stats.getTotalCredit();
            
            // 获取学生信息并更新total_credit字段
            Student student = studentService.getByStudentId(studentId);
            if (student != null) {
                student.setTotalCredit(actualCredit);
                return studentService.updateById(student);
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public int syncAllStudentsCredit() {
        int successCount = 0;
        try {
            // 获取所有学生
            List<Student> students = studentService.list();
            for (Student student : students) {
                if (syncStudentCredit(student.getStudentId())) {
                    successCount++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return successCount;
    }

    @Override
    public List<CollegePassRateDTO> getAllCollegesPassRate() {
        return getAllCollegesPassRate(null);
    }

    @Override
    public List<CollegePassRateDTO> getAllCollegesPassRate(String grade) {
        List<CollegePassRateDTO> result = new ArrayList<>();

        List<Student> students = studentService.list();
        Map<Long, List<Student>> collegeStudentsMap = new HashMap<>();

        for (Student student : students) {
            // 根据年级筛选
            if (grade != null && !"全部".equals(grade)) {
                String studentGradeStr = student.getGrade() != null ? student.getGrade() + "级" : "";
                if (!studentGradeStr.equals(grade)) {
                    continue;
                }
            }

            if (student.getCollegeId() != null) {
                collegeStudentsMap.computeIfAbsent(student.getCollegeId(), k -> new ArrayList<>()).add(student);
            }
        }

        for (Map.Entry<Long, List<Student>> entry : collegeStudentsMap.entrySet()) {
            Long collegeId = entry.getKey();
            List<Student> collegeStudents = entry.getValue();

            CollegePassRateDTO dto = new CollegePassRateDTO();
            dto.setCollegeId(collegeId);

            String collegeName = getCollegeName(collegeId);
            dto.setCollegeName(collegeName);

            dto.setTotalCount(collegeStudents.size());

            int passCount = 0;
            for (Student student : collegeStudents) {
                StudentCreditStatsDTO studentStats = calculateStudentStats(student.getStudentId());
                if (studentStats.getTotalCredit() >= REQUIRED_CREDIT) {
                    passCount++;
                }
            }
            dto.setPassCount(passCount);

            double passRate = collegeStudents.isEmpty() ? 0.0 : (double) passCount / collegeStudents.size() * 100;
            dto.setPassRate(Math.round(passRate * 100.0) / 100.0);

            result.add(dto);
        }

        // 按达标率降序排列
        result.sort((a, b) -> Double.compare(b.getPassRate(), a.getPassRate()));

        return result;
    }

    @Override
    public List<CreditTypeDistributionDTO> getCollegeCreditTypeDistribution(Long collegeId) {
        Map<String, Double> typeCreditMap = new HashMap<>();
        double totalCredit = 0;

        List<Student> students = studentService.getByCollege(collegeId);
        for (Student student : students) {
            List<ActivityParticipant> participants = activityParticipantService.getByStudentId(student.getStudentId());
            if (participants != null) {
                for (ActivityParticipant participant : participants) {
                    if (participant.getActivityType() != null && participant.getFinalCredit() != null) {
                        String typeName = getActivityTypeName(participant.getActivityType());
                        typeCreditMap.put(typeName, typeCreditMap.getOrDefault(typeName, 0.0) + participant.getFinalCredit());
                        totalCredit += participant.getFinalCredit();
                    }
                }
            }

            List<CreditApplication> applications = creditApplicationService.getStudentApplications(student.getStudentId());
            if (applications != null) {
                for (CreditApplication application : applications) {
                    if (application.getAuditStatus() == 2 && application.getActivityType() != null && application.getApplyCredit() != null) {
                        String typeName = getActivityTypeName(application.getActivityType());
                        typeCreditMap.put(typeName, typeCreditMap.getOrDefault(typeName, 0.0) + application.getApplyCredit());
                        totalCredit += application.getApplyCredit();
                    }
                }
            }
        }

        List<CreditTypeDistributionDTO> result = new ArrayList<>();
        for (Map.Entry<String, Double> entry : typeCreditMap.entrySet()) {
            CreditTypeDistributionDTO dto = new CreditTypeDistributionDTO();
            dto.setCreditType(entry.getKey());
            dto.setTotalCredit(entry.getValue());
            double percentage = totalCredit == 0 ? 0.0 : (entry.getValue() / totalCredit) * 100;
            dto.setPercentage(Math.round(percentage * 100.0) / 100.0);
            result.add(dto);
        }

        return result;
    }

    private String getCollegeName(Long collegeId) {
        com.daiwenhao.innovationcreditbackend.entity.College college = collegeService.getById(collegeId);
        if (college != null && college.getName() != null) {
            return college.getName();
        }
        return "学院" + collegeId;
    }

    private String getActivityTypeName(String typeCode) {
        if (typeCode == null) return "未知";
        switch (typeCode) {
            case "competition": return "学科竞赛";
            case "research": return "科研创新";
            case "practice": return "社会实践";
            case "culture": return "文化活动";
            case "volunteer": return "志愿服务";
            default: return typeCode;
        }
    }

    @Override
    public List<CreditRecordDTO> getStudentCreditRecords(String studentId) {
        List<CreditRecordDTO> creditRecords = new ArrayList<>();

        // 获取学生的所有申请记录
        List<CreditApplication> applications = creditApplicationService.getStudentApplications(studentId);
        if (applications != null) {
            for (CreditApplication application : applications) {
                if (application != null && application.getAuditStatus() == 2) {
                    // 只添加通过二级审核的申请
                    CreditRecordDTO record = new CreditRecordDTO();
                    record.setActivityName(application.getActivityName());
                    record.setCreditValue(application.getApplyCredit());
                    record.setAuditStatus(application.getAuditStatus());
                    record.setApplyTime(application.getApplyTime());
                    creditRecords.add(record);
                }
            }
        }

        // 获取学生的活动参与记录（免审核学分）
        List<ActivityParticipant> activityParticipants = activityParticipantService.getByStudentId(studentId);
        if (activityParticipants != null) {
            for (ActivityParticipant participant : activityParticipants) {
                if (participant != null && participant.getFinalCredit() != null) {
                    try {
                        // 创建CreditRecordDTO对象来表示活动参与记录
                        CreditRecordDTO record = new CreditRecordDTO();
                        record.setActivityName(participant.getActivityName());
                        record.setCreditValue(participant.getFinalCredit());
                        record.setAuditStatus(2); // 免审核，视为通过
                        record.setApplyTime(null); // 活动参与记录没有申请时间
                        creditRecords.add(record);
                    } catch (Exception e) {
                        // 忽略异常，继续处理其他记录
                    }
                }
            }
        }

        return creditRecords;
    }

    private StudentCreditStatsDTO calculateStudentStats(String studentId) {
        StudentCreditStatsDTO stats = new StudentCreditStatsDTO();

        // 获取学生的所有申请记录
        List<CreditApplication> applications = creditApplicationService.getStudentApplications(studentId);

        // 计算各类学分
        double totalCredit = 0;
        double pendingCredit = 0;
        double rejectedCredit = 0;
        List<CreditApplication> internalCredits = new ArrayList<>();
        List<CreditApplication> externalCredits = new ArrayList<>();

        if (applications != null) {
            for (CreditApplication application : applications) {
                if (application != null) {
                    if (application.getStatus() == 2) continue; // 跳过被驳回的申请

                    if (application.getAuditStatus() == 2) { // 计算所有审核通过的申请，无论状态如何
                        if (application.getApplyCredit() != null) {
                            totalCredit += application.getApplyCredit();
                        }
                    } else if (application.getStatus() == 0) {
                        if (application.getApplyCredit() != null) {
                            pendingCredit += application.getApplyCredit();
                        }
                    }

                    // 只显示免审核的数据和通过二级审核的数据
                    if (application.getAuditStatus() == 2) {
                        if (application.getActivityId() != null) {
                            internalCredits.add(application);
                        } else {
                            externalCredits.add(application);
                        }
                    }
                }
            }
        }

        // 获取学生的活动参与记录（免审核学分）
        List<ActivityParticipant> activityParticipants = activityParticipantService.getByStudentId(studentId);
        if (activityParticipants != null) {
            for (ActivityParticipant participant : activityParticipants) {
                if (participant != null && participant.getFinalCredit() != null) {
                    try {
                        // 使用ActivityParticipant中的新字段
                        totalCredit += participant.getFinalCredit();
                        
                        // 创建CreditApplication对象来表示活动参与记录
                        CreditApplication activityCredit = new CreditApplication();
                        activityCredit.setStudentId(participant.getStudentId());
                        activityCredit.setActivityId(participant.getActivityId());
                        activityCredit.setActivityName(participant.getActivityName());
                        activityCredit.setActivityType(participant.getActivityType());
                        activityCredit.setLevel(participant.getActivityLevel());
                        activityCredit.setOrganizer(null); // 活动参与记录中没有组织者信息
                        activityCredit.setApplyCredit(participant.getFinalCredit());
                        activityCredit.setAuditStatus(2); // 免审核，视为通过
                        activityCredit.setAuditLevel(2); // 审核级别设为2
                        activityCredit.setStatus(0); // 免审核状态设为0
                        activityCredit.setAuditTime(participant.getCreatedAt()); // 使用创建时间作为审核时间
                        
                        internalCredits.add(activityCredit);
                    } catch (Exception e) {
                        // 忽略异常，继续处理其他记录
                    }
                }
            }
        }

        // 计算达标进度
        double progress = (totalCredit / REQUIRED_CREDIT) * 100;
        if (progress > 100) progress = 100;

        // 设置统计结果
        stats.setTotalCredit(totalCredit);
        stats.setPendingCredit(pendingCredit);
        stats.setRejectedCredit(rejectedCredit);
        stats.setRequiredCredit(REQUIRED_CREDIT);
        stats.setProgress(progress);
        stats.setInternalCredits(internalCredits);
        stats.setExternalCredits(externalCredits);

        return stats;
    }

    private CollegeCreditStatsDTO calculateCollegeStats(Long collegeId) {
        CollegeCreditStatsDTO stats = new CollegeCreditStatsDTO();

        // 获取学院所有学生
        List<Student> students = studentService.getByCollege(collegeId);
        if (students.isEmpty()) {
            return stats;
        }

        // 计算达标率和平均学分
        int passCount = 0;
        double totalCredit = 0;
        Map<String, Double> gradeDistribution = new HashMap<>();
        Map<String, Double> majorDistribution = new HashMap<>();

        for (Student student : students) {
            StudentCreditStatsDTO studentStats = calculateStudentStats(student.getStudentId());
            totalCredit += studentStats.getTotalCredit();
            if (studentStats.getTotalCredit() >= REQUIRED_CREDIT) {
                passCount++;
            }

            // 年级分布
            String gradeKey = "年级" + student.getGrade();
            gradeDistribution.put(gradeKey, gradeDistribution.getOrDefault(gradeKey, 0.0) + studentStats.getTotalCredit());

            // 专业分布
            String majorKey = student.getMajor();
            majorDistribution.put(majorKey, majorDistribution.getOrDefault(majorKey, 0.0) + studentStats.getTotalCredit());
        }

        double passRate = (double) passCount / students.size() * 100;
        double averageCredit = totalCredit / students.size();

        // 班级对比
        Map<String, Object> classComparison = new HashMap<>();
        // 活动贡献
        Map<String, Object> activityContribution = new HashMap<>();
        // 审核数据
        Map<String, Object> auditData = new HashMap<>();

        // 设置统计结果
        stats.setPassRate(passRate);
        stats.setAverageCredit(averageCredit);
        stats.setGradeDistribution(gradeDistribution);
        stats.setMajorDistribution(majorDistribution);
        stats.setClassComparison(classComparison);
        stats.setActivityContribution(activityContribution);
        stats.setAuditData(auditData);

        return stats;
    }

    private SchoolCreditStatsDTO calculateSchoolStats() {
        SchoolCreditStatsDTO stats = new SchoolCreditStatsDTO();

        List<Student> students = studentService.list();
        if (students.isEmpty()) {
            return stats;
        }

        int passCount = 0;
        Map<String, Double> collegeAverageCredit = new HashMap<>();
        Map<String, Double> gradeDistribution = new HashMap<>();
        Map<String, Double> majorDistribution = new HashMap<>();
        Map<Long, Double> collegeTotalCredit = new HashMap<>();
        Map<Long, Integer> collegeStudentCount = new HashMap<>();
        Map<Long, Integer> collegePassCount = new HashMap<>();

        for (Student student : students) {
            StudentCreditStatsDTO studentStats = calculateStudentStats(student.getStudentId());
            if (studentStats.getTotalCredit() >= REQUIRED_CREDIT) {
                passCount++;
            }

            if (student.getCollegeId() != null) {
                collegeTotalCredit.put(student.getCollegeId(), collegeTotalCredit.getOrDefault(student.getCollegeId(), 0.0) + studentStats.getTotalCredit());
                collegeStudentCount.put(student.getCollegeId(), collegeStudentCount.getOrDefault(student.getCollegeId(), 0) + 1);
                if (studentStats.getTotalCredit() >= REQUIRED_CREDIT) {
                    collegePassCount.put(student.getCollegeId(), collegePassCount.getOrDefault(student.getCollegeId(), 0) + 1);
                }
            }

            String gradeKey = "年级" + student.getGrade();
            gradeDistribution.put(gradeKey, gradeDistribution.getOrDefault(gradeKey, 0.0) + studentStats.getTotalCredit());

            String majorKey = student.getMajor();
            majorDistribution.put(majorKey, majorDistribution.getOrDefault(majorKey, 0.0) + studentStats.getTotalCredit());
        }

        for (Long collegeId : collegeTotalCredit.keySet()) {
            double avgCredit = collegeTotalCredit.get(collegeId) / collegeStudentCount.get(collegeId);
            collegeAverageCredit.put("学院" + collegeId, avgCredit);
        }

        double passRate = (double) passCount / students.size() * 100;

        List<CollegePassRateDTO> collegePassRates = new ArrayList<>();
        for (Long collegeId : collegeStudentCount.keySet()) {
            CollegePassRateDTO dto = new CollegePassRateDTO();
            dto.setCollegeId(collegeId);
            dto.setCollegeName(getCollegeName(collegeId));
            dto.setTotalCount(collegeStudentCount.get(collegeId));
            dto.setPassCount(collegePassCount.getOrDefault(collegeId, 0));
            double collegePassRate = collegeStudentCount.get(collegeId) == 0 ? 0.0 : (double) collegePassCount.get(collegeId) / collegeStudentCount.get(collegeId) * 100;
            dto.setPassRate(Math.round(collegePassRate * 100.0) / 100.0);
            collegePassRates.add(dto);
        }

        Map<Long, List<CreditTypeDistributionDTO>> collegeCreditTypeDistribution = new HashMap<>();
        for (Long collegeId : collegeStudentCount.keySet()) {
            collegeCreditTypeDistribution.put(collegeId, getCollegeCreditTypeDistribution(collegeId));
        }

        Map<String, Object> collegeComparison = new HashMap<>();
        Map<String, Object> activitySummary = new HashMap<>();
        Map<String, Object> auditEfficiency = new HashMap<>();

        stats.setPassRate(passRate);
        stats.setCollegeAverageCredit(collegeAverageCredit);
        stats.setGradeDistribution(gradeDistribution);
        stats.setMajorDistribution(majorDistribution);
        stats.setCollegeComparison(collegeComparison);
        stats.setActivitySummary(activitySummary);
        stats.setAuditEfficiency(auditEfficiency);
        stats.setCollegePassRates(collegePassRates);
        stats.setCollegeCreditTypeDistribution(collegeCreditTypeDistribution);

        return stats;
    }

    @Override
    public AdminStatsOverviewDTO getAdminStatsOverview() {
        AdminStatsOverviewDTO dto = new AdminStatsOverviewDTO();

        try {
            List<Student> allStudents = studentService.list();
            dto.setTotalStudents(allStudents.size());

            int passCount = 0;
            double totalCredits = 0.0;
            for (Student student : allStudents) {
                try {
                    StudentCreditStatsDTO studentStats = calculateStudentStats(student.getStudentId());
                    double studentCredit = studentStats.getTotalCredit();
                    totalCredits += studentCredit;
                    if (studentCredit >= REQUIRED_CREDIT) {
                        passCount++;
                    }
                } catch (Exception e) {
                    // Skip students with calculation errors
                }
            }
            dto.setTotalCredits(totalCredits);
            dto.setAvgCredits(allStudents.isEmpty() ? 0.0 : totalCredits / allStudents.size());
            dto.setPassRate(allStudents.isEmpty() ? 0.0f : (float) ((double) passCount / allStudents.size() * 100));

            QueryWrapper<CreditApplication> pendingQuery = new QueryWrapper<>();
            pendingQuery.eq("audit_status", 1);
            pendingQuery.eq("audit_level", 2);
            dto.setPendingAudits(Math.toIntExact(creditApplicationService.count(pendingQuery)));

            LocalDate now = LocalDate.now();
            LocalDate monthStart = now.withDayOfMonth(1);
            LocalDate monthEnd = now.with(TemporalAdjusters.lastDayOfMonth());
            QueryWrapper<Activity> activityQuery = new QueryWrapper<>();
            activityQuery.ge("start_time", monthStart);
            activityQuery.le("start_time", monthEnd);
            dto.setActiveActivities(Math.toIntExact(activityService.count(activityQuery)));
        } catch (Exception e) {
            e.printStackTrace();
        }

        return dto;
    }

    @Override
    public CounselorStatsOverviewDTO getCounselorStatsOverview(Long collegeId) {
        CounselorStatsOverviewDTO dto = new CounselorStatsOverviewDTO();

        try {
            List<Student> collegeStudents = studentService.getByCollege(collegeId);
            dto.setTotalStudents(collegeStudents.size());

            int passCount = 0;
            for (Student student : collegeStudents) {
                try {
                    StudentCreditStatsDTO studentStats = calculateStudentStats(student.getStudentId());
                    if (studentStats.getTotalCredit() >= REQUIRED_CREDIT) {
                        passCount++;
                    }
                } catch (Exception e) {
                    // Skip students with calculation errors
                }
            }
            dto.setPassRate(collegeStudents.isEmpty() ? 0.0f : (float) ((double) passCount / collegeStudents.size() * 100));

            QueryWrapper<CreditApplication> pendingQuery = new QueryWrapper<>();
            pendingQuery.eq("college_id", collegeId);
            pendingQuery.eq("audit_status", 0);
            pendingQuery.eq("audit_level", 1);
            dto.setPendingAudits(Math.toIntExact(creditApplicationService.count(pendingQuery)));

            LocalDate now = LocalDate.now();
            LocalDate monthStart = now.withDayOfMonth(1);
            LocalDate monthEnd = now.with(TemporalAdjusters.lastDayOfMonth());
            QueryWrapper<ActivityParticipant> exemptQuery = new QueryWrapper<>();
            exemptQuery.eq("college_id", collegeId);
            exemptQuery.ge("created_at", monthStart);
            exemptQuery.le("created_at", monthEnd);
            List<ActivityParticipant> exemptParticipants = activityParticipantService.list(exemptQuery);
            double exemptCredits = 0.0;
            for (ActivityParticipant participant : exemptParticipants) {
                if (participant.getFinalCredit() != null) {
                    exemptCredits += participant.getFinalCredit();
                }
            }
            dto.setExemptCredits(exemptCredits);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return dto;
    }

    @Override
    public ClassCreditStatsDTO getClassCreditStats(Long collegeId) {
        ClassCreditStatsDTO dto = new ClassCreditStatsDTO();
        List<String> classNames = new ArrayList<>();
        List<Integer> passRates = new ArrayList<>();

        try {
            List<Student> collegeStudents = studentService.getByCollege(collegeId);
            Map<String, List<Student>> classStudentsMap = new HashMap<>();
            for (Student student : collegeStudents) {
                String className = student.getClassName();
                if (className != null) {
                    classStudentsMap.computeIfAbsent(className, k -> new ArrayList<>()).add(student);
                }
            }

            List<String> sortedClassNames = new ArrayList<>(classStudentsMap.keySet());
            Collections.sort(sortedClassNames);

            for (String className : sortedClassNames) {
                classNames.add(className);
                List<Student> students = classStudentsMap.get(className);
                int passCount = 0;
                int totalCount = students.size();
                for (Student student : students) {
                    try {
                        StudentCreditStatsDTO studentStats = calculateStudentStats(student.getStudentId());
                        if (studentStats.getTotalCredit() >= REQUIRED_CREDIT) {
                            passCount++;
                        }
                    } catch (Exception e) {
                        // Skip students with calculation errors
                    }
                }
                int passRate = totalCount > 0 ? (int) ((double) passCount / totalCount * 100) : 0;
                passRates.add(passRate);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        dto.setClassNames(classNames);
        dto.setPassRates(passRates);
        return dto;
    }

    @Override
    public AuditTrendDTO getAuditTrend(Long collegeId) {
        AuditTrendDTO dto = new AuditTrendDTO();
        List<String> dates = new ArrayList<>();
        List<Integer> passedCount = new ArrayList<>();
        List<Integer> pendingCount = new ArrayList<>();

        try {
            LocalDate today = LocalDate.now();
            for (int i = 6; i >= 0; i--) {
                LocalDate date = today.minusDays(i);
                DayOfWeek dayOfWeek = date.getDayOfWeek();
                String dayName = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.CHINESE);
                dates.add(dayName);

                LocalDate finalDate = date;
                QueryWrapper<CreditApplication> query = new QueryWrapper<>();
                query.eq("college_id", collegeId);
                query.apply("DATE(apply_time) = {0}", finalDate);

                int passed = 0;
                int pending = 0;
                List<CreditApplication> applications = creditApplicationService.list(query);
                for (CreditApplication application : applications) {
                    if (application.getAuditStatus() == 2) {
                        passed++;
                    } else if (application.getAuditStatus() == 0) {
                        pending++;
                    }
                }
                passedCount.add(passed);
                pendingCount.add(pending);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        dto.setDates(dates);
        dto.setPassedCount(passedCount);
        dto.setPendingCount(pendingCount);
        return dto;
    }

    @Override
    public List<StudentCreditListDTO> getStudentCreditList(Long collegeId, String grade, String className, String status) {
        List<StudentCreditListDTO> result = new ArrayList<>();

        List<Student> students = studentService.getByCollege(collegeId);

        for (Student student : students) {
            if (grade != null && !grade.isEmpty() && !String.valueOf(student.getGrade()).equals(grade)) {
                continue;
            }

            String studentClassName = student.getClassName();
            if (className != null && !className.isEmpty()) {
                if (studentClassName == null || !studentClassName.equals(className)) {
                    continue;
                }
            }

            StudentCreditStatsDTO studentStats = calculateStudentStats(student.getStudentId());
            double totalCredit = studentStats.getTotalCredit();

            if ("passed".equals(status) && totalCredit < REQUIRED_CREDIT) {
                continue;
            }
            if ("unpassed".equals(status) && totalCredit >= REQUIRED_CREDIT) {
                continue;
            }

            StudentCreditListDTO dto = new StudentCreditListDTO();
            dto.setName(student.getName());
            dto.setStudentId(student.getStudentId());
            dto.setCollegeId(student.getCollegeId());
            dto.setMajor(student.getMajor());
            dto.setClassName(student.getClassName());
            dto.setGrade(student.getGrade());
            dto.setTotalCredit(totalCredit);
            int passRate = (int) Math.min(Math.round((totalCredit / REQUIRED_CREDIT) * 100), 100);
            dto.setPassRate(passRate);
            result.add(dto);
        }

        return result;
    }

    @Override
    public List<MajorCreditRankingDTO> getMajorCreditRanking(String grade, String major) {
        List<Student> students = studentService.list();
        List<MajorCreditRankingDTO> result = new ArrayList<>();

        for (Student student : students) {
            // 根据年级筛选
            boolean gradeMatch = grade == null || "全部".equals(grade);
            if (!gradeMatch) {
                String studentGradeStr = student.getGrade() != null ? student.getGrade() + "级" : "";
                gradeMatch = studentGradeStr.equals(grade);
            }

            // 根据专业筛选
            boolean majorMatch = major == null || major.isEmpty() || (student.getMajor() != null && student.getMajor().equals(major));

            if (gradeMatch && majorMatch) {
                MajorCreditRankingDTO dto = new MajorCreditRankingDTO();
                dto.setStudentName(student.getName());
                dto.setStudentNo(student.getStudentId());
                dto.setMajor(student.getMajor());

                // 计算学生的总学分
                try {
                    StudentCreditStatsDTO stats = calculateStudentStats(student.getStudentId());
                    dto.setTotalCredit(stats.getTotalCredit());
                } catch (Exception e) {
                    dto.setTotalCredit(0.0);
                }

                result.add(dto);
            }
        }

        // 按总学分降序排列
        result.sort((a, b) -> Double.compare(b.getTotalCredit(), a.getTotalCredit()));

        // 取前10条记录
        return result.stream().limit(10).collect(Collectors.toList());
    }
}
