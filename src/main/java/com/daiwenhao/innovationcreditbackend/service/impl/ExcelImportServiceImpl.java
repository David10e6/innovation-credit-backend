package com.daiwenhao.innovationcreditbackend.service.impl;

import com.daiwenhao.innovationcreditbackend.service.ExcelImportService;
import com.daiwenhao.innovationcreditbackend.service.StudentService;
import com.daiwenhao.innovationcreditbackend.service.ActivityService;
import com.daiwenhao.innovationcreditbackend.service.CollegeService;
import com.daiwenhao.innovationcreditbackend.entity.Student;
import com.daiwenhao.innovationcreditbackend.entity.College;
import com.daiwenhao.innovationcreditbackend.utils.ExcelUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Excel导入服务实现类
 * 实现通用的Excel导入功能，支持不同业务模块的调用
 */
@Service
public class ExcelImportServiceImpl implements ExcelImportService {

    @Resource
    private StudentService studentService;

    @Resource
    private ActivityService activityService;

    @Resource
    private CollegeService collegeService;

    @Override
    public Map<String, Object> importExcel(MultipartFile file, String importType, Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        List<String> errorMessages = new ArrayList<>();

        try {
            if ("student".equals(importType)) {
                // 获取当前用户信息用于权限检查
                com.daiwenhao.innovationcreditbackend.entity.User currentUser = 
                    (com.daiwenhao.innovationcreditbackend.entity.User) params.get("currentUser");
                
                // 导入学生信息
                Map<String, Object> importResult = importStudents(file, currentUser);
                successCount = (int) importResult.get("successCount");
                failCount = (int) importResult.get("failCount");
                errorMessages = (List<String>) importResult.get("errorMessages");
            } else if ("participant".equals(importType)) {
                // 导入活动参与者
                Long activityId = (Long) params.get("activityId");
                if (activityId == null) {
                    errorMessages.add("活动ID不能为空");
                    failCount = 1;
                } else {
                    try {
                        // 先验证活动是否存在
                        com.daiwenhao.innovationcreditbackend.entity.Activity activity = activityService.getById(activityId);
                        if (activity == null) {
                            errorMessages.add("活动ID " + activityId + " 不存在");
                            failCount = 1;
                        } else {
                            activityService.importParticipants(file, activityId);
                            successCount = 1;
                        }
                    } catch (Exception e) {
                        errorMessages.add("导入失败: " + e.getMessage());
                        failCount = 1;
                    }
                }
            } else {
                errorMessages.add("不支持的导入类型");
                failCount = 1;
            }
        } catch (Exception e) {
            errorMessages.add("导入过程中发生错误: " + e.getMessage());
            failCount = 1;
        }

        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("errorMessages", errorMessages);
        return result;
    }

    @Override
    public boolean validateExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return false;
        }

        String fileName = file.getOriginalFilename();
        if (fileName == null || !fileName.toLowerCase().endsWith(".xlsx")) {
            return false;
        }

        try (InputStream inputStream = file.getInputStream()) {
            // 尝试读取文件，验证是否为有效的Excel文件
            org.apache.poi.ss.usermodel.Workbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook(inputStream);
            workbook.close();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public List<Map<String, Object>> parseExcelPreview(MultipartFile file) {
        List<Map<String, Object>> previewList = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream()) {
            List<Student> students = ExcelUtils.parseStudentExcel(inputStream);

            for (Student student : students) {
                Map<String, Object> studentData = new HashMap<>();
                studentData.put("studentId", student.getStudentId());
                studentData.put("name", student.getName());
                studentData.put("major", student.getMajor());
                studentData.put("className", student.getClassName());

                if (student.getCollegeId() != null) {
                    College college = collegeService.getById(student.getCollegeId());
                    studentData.put("college", college != null ? college.getName() : "");
                } else {
                    studentData.put("college", "");
                }

                previewList.add(studentData);
            }
        } catch (Exception e) {
            throw new RuntimeException("解析Excel预览数据失败: " + e.getMessage());
        }

        return previewList;
    }

    /**
     * 导入学生信息
     * @param file Excel文件
     * @param currentUser 当前用户信息
     * @return 导入结果
     */
    @Transactional
    private Map<String, Object> importStudents(MultipartFile file, com.daiwenhao.innovationcreditbackend.entity.User currentUser) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        List<String> errorMessages = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream()) {
            List<Student> students = ExcelUtils.parseStudentExcel(inputStream);

            for (Student student : students) {
                try {
                    // 权限检查
                    if (currentUser != null && "college".equals(currentUser.getRole())) {
                        // 辅导员只能导入本学院的学生信息
                        if (student.getCollegeId() == null || !currentUser.getCollegeId().equals(student.getCollegeId())) {
                            throw new RuntimeException("无权导入其他学院学生信息");
                        }
                    }
                    
                    // 基础数据验证
                    if (student.getStudentId() == null || student.getStudentId().isEmpty()) {
                        throw new RuntimeException("学号不能为空");
                    }
                    if (student.getName() == null || student.getName().isEmpty()) {
                        throw new RuntimeException("姓名不能为空");
                    }
                    if (student.getCollegeId() == null) {
                        throw new RuntimeException("学院ID不能为空");
                    }
                    if (student.getMajor() == null || student.getMajor().isEmpty()) {
                        throw new RuntimeException("专业不能为空");
                    }
                    if (student.getClassName() == null || student.getClassName().isEmpty()) {
                        throw new RuntimeException("班级不能为空");
                    }
                    
                    // 检查学生是否已存在
                    Student existingStudent = studentService.getByStudentId(student.getStudentId());
                    if (existingStudent != null) {
                        // 更新现有学生信息 - 保持total_credit不变
                        existingStudent.setName(student.getName());
                        existingStudent.setCollegeId(student.getCollegeId());
                        existingStudent.setMajor(student.getMajor());
                        existingStudent.setClassName(student.getClassName());
                        // 如果Excel中提供了年级则更新，否则保持原样
                        if (student.getGrade() != null) {
                            existingStudent.setGrade(student.getGrade());
                        }
                        if (student.getStatus() != null && !student.getStatus().isEmpty()) {
                            existingStudent.setStatus(student.getStatus());
                        }
                        // 更新classId（从studentId的前十位提取）
                        if (existingStudent.getStudentId() != null && existingStudent.getStudentId().length() >= 10) {
                            existingStudent.setClassId(existingStudent.getStudentId().substring(0, 10));
                        }
                        studentService.updateById(existingStudent);
                    } else {
                        // 使用统一的方法保存新学生信息
                        // saveStudentWithUser会自动处理：年级提取、classId提取、默认值、创建用户
                        studentService.saveStudentWithUser(student);
                    }
                    successCount++;
                } catch (Exception e) {
                    String studentId = student.getStudentId() != null ? student.getStudentId() : "未知";
                    errorMessages.add("导入学生失败 (学号: " + studentId + "): " + e.getMessage());
                    failCount++;
                }
            }
        } catch (Exception e) {
            errorMessages.add("解析Excel文件失败: " + e.getMessage());
            failCount = 1;
        }

        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("errorMessages", errorMessages);
        return result;
    }
}
