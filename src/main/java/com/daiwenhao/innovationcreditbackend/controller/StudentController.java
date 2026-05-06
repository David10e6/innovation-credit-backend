package com.daiwenhao.innovationcreditbackend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.daiwenhao.innovationcreditbackend.entity.Student;
import com.daiwenhao.innovationcreditbackend.entity.User;
import com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO;
import com.daiwenhao.innovationcreditbackend.entity.vo.StudentVO;
import com.daiwenhao.innovationcreditbackend.service.StudentService;
import com.daiwenhao.innovationcreditbackend.service.ExcelImportService;
import com.daiwenhao.innovationcreditbackend.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/student", "/admin/student"})
public class StudentController {

    @Resource
    private StudentService studentService;
    
    @Resource
    private ExcelImportService excelImportService;
    
    @Resource
    private UserService userService;

    @GetMapping("/{id}")
    public ResponseVO getById(@PathVariable Long id) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        StudentVO student = studentService.getStudentVOById(id);
        
        if (student == null) {
            return ResponseVO.error("学生不存在");
        }
        
        // 权限检查
        if ("student".equals(user.getRole())) {
            // 学生只能访问自己的信息
            if (!user.getStudentId().equals(student.getStudentId())) {
                return ResponseVO.error("无权访问其他学生信息");
            }
        } else if ("college".equals(user.getRole())) {
            // 辅导员只能访问本学院的学生信息
            if (!user.getCollegeId().equals(student.getCollegeId())) {
                return ResponseVO.error("无权访问其他学院学生信息");
            }
        }
        // 学校管理员可以访问所有学生信息
        
        return ResponseVO.success(student);
    }

    @GetMapping("/list")
    public ResponseVO list() {
        List<com.daiwenhao.innovationcreditbackend.entity.dto.StudentListDTO> students = studentService.getStudentList();
        return ResponseVO.success(students);
    }

    @GetMapping("/page")
    public ResponseVO getPage(@RequestParam Integer current, @RequestParam Integer size) {
        IPage<Student> page = studentService.page(new Page<>(current, size));
        return ResponseVO.success(page);
    }

    @GetMapping("/college/{collegeId}")
    public ResponseVO getByCollege(@PathVariable Long collegeId) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        
        // 权限检查
        if ("college".equals(user.getRole())) {
            // 辅导员只能访问本学院的学生信息
            if (!user.getCollegeId().equals(collegeId)) {
                return ResponseVO.error("无权访问其他学院学生信息");
            }
        }
        // 学校管理员可以访问所有学院的学生信息
        // 学生只能访问自己所在学院的学生信息
        
        List<StudentVO> students = studentService.getStudentVOByCollegeId(collegeId);
        return ResponseVO.success(students);
    }

    @GetMapping("/batch")
    public ResponseVO batchQuery(
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) String major,
            @RequestParam(required = false) String className) {
        List<StudentVO> students = studentService.batchQueryStudentVO(collegeId, major, className);
        return ResponseVO.success(students);
    }

    @GetMapping("/info")
    public ResponseVO getCurrentStudentInfo() {
        try {
            System.out.println("开始获取学生信息");
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            System.out.println("获取到principal: " + principal.getClass().getName());
            if (!(principal instanceof User)) {
                return ResponseVO.error("未授权访问");
            }
            
            User user = (User) principal;
            System.out.println("获取到用户信息: " + user.getUsername() + ", role: " + user.getRole() + ", studentId: " + user.getStudentId());
            if (!"student".equals(user.getRole())) {
                return ResponseVO.error("只有学生可以访问此接口");
            }
            
            // 获取学生学号：优先使用studentId字段，如果为null则使用username字段
            String studentId = user.getStudentId();
            if (studentId == null || studentId.isEmpty()) {
                studentId = user.getUsername();
                System.out.println("使用username作为studentId: " + studentId);
            }
            
            if (studentId == null || studentId.isEmpty()) {
                return ResponseVO.error("学生信息不存在");
            }
            
            System.out.println("开始查询学生信息，studentId: " + studentId);
            StudentVO student = studentService.getStudentVOByStudentId(studentId);
            System.out.println("查询到学生信息: " + student);
            if (student == null) {
                return ResponseVO.error("学生信息不存在");
            }
            
            return ResponseVO.success(student);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.error("服务器内部错误: " + e.getMessage());
        }
    }
    
    /**
     * 根据学生ID获取学生信息
     * @param studentId 学生ID
     * @return 学生信息
     */
    @GetMapping("/info/{studentId}")
    public ResponseVO getStudentInfoByStudentId(@PathVariable String studentId) {
        try {
            System.out.println("开始获取学生信息，studentId: " + studentId);
            StudentVO student = studentService.getStudentVOByStudentId(studentId);
            System.out.println("查询到学生信息: " + student);
            if (student == null) {
                return ResponseVO.error("学生信息不存在");
            }
            
            return ResponseVO.success(student);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.error("服务器内部错误: " + e.getMessage());
        }
    }
    
    /**
     * 获取按班级分组的学生列表
     * @param collegeId 学院ID
     * @return 按班级分组的学生列表
     */
    @GetMapping("/college/{collegeId}/class-group")
    public ResponseVO getStudentsByClassGroup(@PathVariable Long collegeId) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        
        // 权限检查
        if ("college".equals(user.getRole())) {
            // 辅导员只能访问本学院的学生信息
            if (!user.getCollegeId().equals(collegeId)) {
                return ResponseVO.error("无权访问其他学院学生信息");
            }
        }
        // 学校管理员可以访问所有学院的学生信息
        // 学生只能访问自己所在学院的学生信息
        
        List<com.daiwenhao.innovationcreditbackend.entity.dto.ClassStudentGroupDTO> students = studentService.getStudentsByClassGroup(collegeId);
        return ResponseVO.success(students);
    }
    
    /**
     * 获取学院所有班级
     * @param collegeId 学院ID
     * @return 学院所有班级列表
     */
    @GetMapping("/college/{collegeId}/classes")
    public ResponseVO getCollegeClasses(@PathVariable Long collegeId) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        
        // 权限检查
        if ("college".equals(user.getRole())) {
            // 辅导员只能访问本学院的班级信息
            if (!user.getCollegeId().equals(collegeId)) {
                return ResponseVO.error("无权访问其他学院班级信息");
            }
        }
        // 学校管理员可以访问所有学院的班级信息
        // 学生只能访问自己所在学院的班级信息
        
        List<String> classes = studentService.getCollegeClasses(collegeId);
        return ResponseVO.success(classes);
    }

    @GetMapping("/college/{collegeId}/grades")
    public ResponseVO getCollegeGrades(@PathVariable Long collegeId) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }

        User user = (User) principal;

        if ("college".equals(user.getRole())) {
            if (!user.getCollegeId().equals(collegeId)) {
                return ResponseVO.error("无权访问其他学院班级信息");
            }
        }

        List<Integer> grades = studentService.getCollegeGrades(collegeId);
        return ResponseVO.success(grades);
    }

    @GetMapping("/college/{collegeId}/grades/{grade}/classes")
    public ResponseVO getCollegeClassesByGrade(@PathVariable Long collegeId, @PathVariable Integer grade) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }

        User user = (User) principal;

        if ("college".equals(user.getRole())) {
            if (!user.getCollegeId().equals(collegeId)) {
                return ResponseVO.error("无权访问其他学院班级信息");
            }
        }

        List<String> classes = studentService.getCollegeClassesByGrade(collegeId, grade);
        return ResponseVO.success(classes);
    }

    @GetMapping("/college/{collegeId}/students")
    public ResponseVO getStudentsByGradeAndClass(@PathVariable Long collegeId,
                                                 @RequestParam Integer grade,
                                                 @RequestParam String className) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }

        User user = (User) principal;

        if ("college".equals(user.getRole())) {
            if (!user.getCollegeId().equals(collegeId)) {
                return ResponseVO.error("无权访问其他学院学生信息");
            }
        }

        List<Student> students = studentService.getStudentsByGradeAndClass(collegeId, grade, className);
        return ResponseVO.success(students);
    }

    /**
     * 保存学生信息
     * @param student 学生信息
     * @return 保存结果
     */
    @PostMapping("/save")
    public ResponseVO save(@RequestBody Student student) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        
        // 权限检查
        if ("student".equals(user.getRole())) {
            return ResponseVO.error("学生无权添加学生信息");
        } else if ("college".equals(user.getRole())) {
            // 辅导员只能添加本学院的学生信息
            if (student.getCollegeId() == null || !user.getCollegeId().equals(student.getCollegeId())) {
                return ResponseVO.error("无权添加其他学院学生信息");
            }
        }
        // 学校管理员可以添加任何学院的学生信息
        
        try {
            boolean result = studentService.saveStudentWithUser(student);
            if (result) {
                return ResponseVO.success();
            } else {
                return ResponseVO.error("保存失败");
            }
        } catch (Exception e) {
            return ResponseVO.error("保存失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新学生信息
     * @param student 学生信息
     * @return 更新结果
     */
    @PutMapping("/update")
    public ResponseVO update(@RequestBody Student student) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        
        // 权限检查
        if ("student".equals(user.getRole())) {
            return ResponseVO.error("学生无权修改学生信息");
        }
        
        try {
            boolean result = studentService.updateStudent(student);
            if (result) {
                return ResponseVO.success();
            } else {
                return ResponseVO.error("更新失败");
            }
        } catch (Exception e) {
            return ResponseVO.error("更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 搜索学生
     * @param keyword 搜索关键词
     * @return 搜索结果
     */
    @GetMapping("/admin/search")
    public ResponseVO search(@RequestParam String keyword) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        try {
            List<StudentVO> students = studentService.searchStudentsVO(keyword);
            return ResponseVO.success(students);
        } catch (Exception e) {
            return ResponseVO.error("搜索失败: " + e.getMessage());
        }
    }
    
    /**
     * 新增学生（POST /admin/student/add）
     * @param student 学生信息
     * @return 保存结果
     */
    @PostMapping("/add")
    public ResponseVO add(@RequestBody Student student) {
        return save(student);
    }
    
    /**
     * 编辑学生（POST /admin/student/update）
     * @param student 学生信息
     * @return 更新结果
     */
    @PostMapping("/update")
    public ResponseVO edit(@RequestBody Student student) {
        return update(student);
    }
    
    /**
     * Excel导入学生（POST /admin/student/import）
     * @param file Excel文件
     * @return 导入结果
     */
    @PostMapping("/import")
    public ResponseVO importStudent(@RequestParam("file") MultipartFile file) {
        try {
            // 获取当前用户信息
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = null;
            
            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof User) {
                    currentUser = (User) principal;
                } else if (principal instanceof String) {
                    // 如果principal是用户名，从数据库查询
                    currentUser = userService.getByUsername((String) principal);
                }
            }
            
            if (currentUser == null) {
                return ResponseVO.error("未授权访问，请先登录");
            }
            
            // 验证Excel文件
            if (!excelImportService.validateExcel(file)) {
                return ResponseVO.error("无效的Excel文件，请上传.xlsx格式的文件");
            }
            
            // 构建参数
            Map<String, Object> params = new HashMap<>();
            params.put("currentUser", currentUser);
            
            // 调用导入服务
            Map<String, Object> result = excelImportService.importExcel(file, "student", params);
            
            return ResponseVO.success(result);
        } catch (Exception e) {
            return ResponseVO.error("导入失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除学生（DELETE /admin/student/delete/{studentId}）
     * @param studentId 学生ID（学号）
     * @return 删除结果
     */
    @DeleteMapping("/delete/{studentId}")
    public ResponseVO deleteStudent(@PathVariable String studentId) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User)) {
            return ResponseVO.error("未授权访问");
        }
        
        User user = (User) principal;
        
        // 权限检查
        if ("student".equals(user.getRole())) {
            return ResponseVO.error("学生无权删除学生信息");
        }
        
        try {
            // 根据学号查询学生
            Student student = studentService.getByStudentId(studentId);
            if (student == null) {
                return ResponseVO.error("学生不存在");
            }
            
            // 权限检查：辅导员只能删除本学院的学生
            if ("college".equals(user.getRole())) {
                if (!user.getCollegeId().equals(student.getCollegeId())) {
                    return ResponseVO.error("无权删除其他学院学生信息");
                }
            }
            
            // 删除学生
            boolean result = studentService.removeById(student.getId());
            if (result) {
                return ResponseVO.success();
            } else {
                return ResponseVO.error("删除失败");
            }
        } catch (Exception e) {
            return ResponseVO.error("删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取年级列表（GET /admin/grade/list）
     * @return 年级列表，如 ["2021", "2022", ...]
     */
    @GetMapping("/grade/list")
    public ResponseVO getGradeList() {
        List<Integer> grades = studentService.getAllGradesRaw();
        return ResponseVO.success(grades);
    }
}
