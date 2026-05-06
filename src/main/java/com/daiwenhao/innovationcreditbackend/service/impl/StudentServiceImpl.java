package com.daiwenhao.innovationcreditbackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.daiwenhao.innovationcreditbackend.dao.StudentMapper;
import com.daiwenhao.innovationcreditbackend.entity.Student;
import com.daiwenhao.innovationcreditbackend.entity.User;
import com.daiwenhao.innovationcreditbackend.entity.vo.StudentVO;
import com.daiwenhao.innovationcreditbackend.service.StudentService;
import com.daiwenhao.innovationcreditbackend.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import java.util.List;

@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

    @Resource
    private UserService userService;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Resource
    private com.daiwenhao.innovationcreditbackend.service.CollegeService collegeService;

    @Resource
    @Lazy
    private com.daiwenhao.innovationcreditbackend.service.CreditStatsService creditStatsService;

    private static final String DEFAULT_PASSWORD = "123456";

    @Override
    public List<Student> getByCollege(Long collegeId) {
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.eq("college_id", collegeId);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<Student> getByMajor(String major) {
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.eq("major", major);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<Student> getByClass(String className) {
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.eq("class_name", className);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<Student> batchQuery(Long collegeId, String major, String className) {
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        if (collegeId != null) {
            wrapper.eq("college_id", collegeId);
        }
        if (major != null && !major.isEmpty()) {
            wrapper.eq("major", major);
        }
        if (className != null && !className.isEmpty()) {
            wrapper.eq("class_name", className);
        }
        return baseMapper.selectList(wrapper);
    }

    @Override
    public Student getByStudentId(String studentId) {
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.eq("student_id", studentId);
        return baseMapper.selectOne(wrapper);
    }
    
    @Override
    public List<Student> searchStudents(String keyword) {
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.like("student_id", keyword)
               .or().like("name", keyword)
               .or().like("major", keyword)
               .or().like("class_name", keyword);
        return baseMapper.selectList(wrapper);
    }
    
    @Override
    public StudentVO getStudentVOById(Long id) {
        StudentVO studentVO = baseMapper.selectStudentVOById(id);
        if (studentVO != null) {
            calculatePassRateForStudent(studentVO);
        }
        return studentVO;
    }
    
    @Override
    public StudentVO getStudentVOByStudentId(String studentId) {
        StudentVO studentVO = baseMapper.selectStudentVOByStudentId(studentId);
        if (studentVO != null) {
            calculatePassRateForStudent(studentVO);
        }
        return studentVO;
    }
    
    @Override
    public List<StudentVO> getAllStudentVO() {
        List<StudentVO> studentVOs = baseMapper.selectAllStudentVO();
        return calculatePassRateForStudentList(studentVOs);
    }
    
    @Override
    public List<StudentVO> getStudentVOByCollegeId(Long collegeId) {
        List<StudentVO> studentVOs = baseMapper.selectStudentVOByCollegeId(collegeId);
        return calculatePassRateForStudentList(studentVOs);
    }
    
    @Override
    public List<StudentVO> batchQueryStudentVO(Long collegeId, String major, String className) {
        List<StudentVO> studentVOs = baseMapper.selectStudentVOByBatch(collegeId, major, className);
        return calculatePassRateForStudentList(studentVOs);
    }
    
    /**
     * 为学生列表计算达标率
     * @param studentVOs 学生列表
     * @return 计算达标率后的学生列表
     */
    private List<StudentVO> calculatePassRateForStudentList(List<StudentVO> studentVOs) {
        for (StudentVO studentVO : studentVOs) {
            calculatePassRateForStudent(studentVO);
        }
        return studentVOs;
    }
    
    /**
     * 为单个学生计算达标率
     * @param studentVO 学生
     */
    private void calculatePassRateForStudent(StudentVO studentVO) {
        // 达标学分要求（默认4分）
        final double REQUIRED_CREDIT = 4.0;
        
        Double totalCredit = studentVO.getTotalCredit() != null ? studentVO.getTotalCredit() : 0.0;
        int passRate = 0;
        if (totalCredit > 0) {
            passRate = (int) Math.min(Math.round((totalCredit / REQUIRED_CREDIT) * 100), 100);
        }
        studentVO.setPassRate(passRate);
    }
    
    @Override
    public boolean updateStudentCredit(String studentId, Double credit) {
        Student student = getByStudentId(studentId);
        if (student != null) {
            student.setTotalCredit(credit);
            return updateById(student);
        }
        return false;
    }

    @Override
    public List<com.daiwenhao.innovationcreditbackend.entity.dto.ClassStudentGroupDTO> getStudentsByClassGroup(Long collegeId) {
        List<StudentVO> studentVOs = getStudentVOByCollegeId(collegeId);

        java.util.Map<String, java.util.List<com.daiwenhao.innovationcreditbackend.entity.dto.StudentWithStatusDTO>> classMap = new java.util.HashMap<>();

        for (StudentVO studentVO : studentVOs) {
            com.daiwenhao.innovationcreditbackend.entity.dto.StudentWithStatusDTO studentWithStatus = new com.daiwenhao.innovationcreditbackend.entity.dto.StudentWithStatusDTO();
            studentWithStatus.setId(studentVO.getId());
            studentWithStatus.setStudentId(studentVO.getStudentId());
            studentWithStatus.setName(studentVO.getName());
            studentWithStatus.setMajor(studentVO.getMajor());
            studentWithStatus.setClassName(studentVO.getClassName());
            studentWithStatus.setCollegeId(studentVO.getCollegeId());
            studentWithStatus.setCollegeName(studentVO.getCollegeName());
            studentWithStatus.setGrade(studentVO.getGrade());
            studentWithStatus.setStatus(studentVO.getStatus());
            studentWithStatus.setTotalCredit(studentVO.getTotalCredit());

            double totalCredit = studentVO.getTotalCredit() != null ? studentVO.getTotalCredit() : 0.0;
            String creditStatus = totalCredit >= 4.0 ? "完成" : "未完成";
            studentWithStatus.setCreditStatus(creditStatus);

            String key = studentVO.getGrade() + "-" + studentVO.getClassName();
            if (!classMap.containsKey(key)) {
                classMap.put(key, new java.util.ArrayList<>());
            }
            classMap.get(key).add(studentWithStatus);
        }

        List<com.daiwenhao.innovationcreditbackend.entity.dto.ClassStudentGroupDTO> result = new java.util.ArrayList<>();
        for (java.util.Map.Entry<String, java.util.List<com.daiwenhao.innovationcreditbackend.entity.dto.StudentWithStatusDTO>> entry : classMap.entrySet()) {
            com.daiwenhao.innovationcreditbackend.entity.dto.ClassStudentGroupDTO group = new com.daiwenhao.innovationcreditbackend.entity.dto.ClassStudentGroupDTO();
            String[] parts = entry.getKey().split("-", 2);
            group.setGrade(Integer.parseInt(parts[0]));
            group.setClassName(parts[1]);
            group.setStudents(entry.getValue());
            result.add(group);
        }

        return result;
    }

    @Override
    public List<String> getCollegeClasses(Long collegeId) {
        List<Student> students = getByCollege(collegeId);
        java.util.Set<String> classSet = new java.util.HashSet<>();
        for (Student student : students) {
            if (student.getClassName() != null && !student.getClassName().isEmpty()) {
                classSet.add(student.getClassName());
            }
        }
        return new java.util.ArrayList<>(classSet);
    }

    @Override
    public List<Integer> getCollegeGrades(Long collegeId) {
        List<Student> students = getByCollege(collegeId);
        java.util.Set<Integer> gradeSet = new java.util.HashSet<>();
        for (Student student : students) {
            if (student.getGrade() != null) {
                gradeSet.add(student.getGrade());
            }
        }
        java.util.List<Integer> grades = new java.util.ArrayList<>(gradeSet);
        java.util.Collections.sort(grades, java.util.Collections.reverseOrder());
        return grades;
    }

    @Override
    public List<String> getCollegeClassesByGrade(Long collegeId, Integer grade) {
        List<Student> students = getByCollege(collegeId);
        java.util.Set<String> classSet = new java.util.HashSet<>();
        for (Student student : students) {
            if (student.getGrade() != null && student.getGrade().equals(grade)
                    && student.getClassName() != null && !student.getClassName().isEmpty()) {
                classSet.add(student.getClassName());
            }
        }
        return new java.util.ArrayList<>(classSet);
    }

    @Override
    public List<Student> getStudentsByGradeAndClass(Long collegeId, Integer grade, String className) {
        List<Student> students = getByCollege(collegeId);
        java.util.List<Student> result = new java.util.ArrayList<>();
        for (Student student : students) {
            if (student.getGrade() != null && student.getGrade().equals(grade)
                    && student.getClassName() != null && student.getClassName().equals(className)) {
                result.add(student);
            }
        }
        return result;
    }

    @Override
    public java.util.Map<String, java.util.List<Student>> getStudentsByClass() {
        // 获取所有学生
        List<Student> students = list();
        
        // 按班级分组
        java.util.Map<String, java.util.List<Student>> classMap = new java.util.HashMap<>();
        for (Student student : students) {
            String className = student.getClassName();
            if (className != null && !className.isEmpty()) {
                if (!classMap.containsKey(className)) {
                    classMap.put(className, new java.util.ArrayList<>());
                }
                classMap.get(className).add(student);
            }
        }
        
        return classMap;
    }

    @Override
    @Transactional
    public boolean saveStudentWithUser(Student student) {
        if (student.getStudentId() != null && student.getStudentId().length() >= 4) {
            try {
                int grade = Integer.parseInt(student.getStudentId().substring(0, 4));
                student.setGrade(grade);
            } catch (NumberFormatException e) {
            }
        }

        if (student.getStatus() == null || student.getStatus().isEmpty()) {
            student.setStatus("1");
        }
        student.setTotalCredit(0.0);

        // 从 studentId 的前十位提取 classId
        if (student.getStudentId() != null && student.getStudentId().length() >= 10) {
            student.setClassId(student.getStudentId().substring(0, 10));
        }

        boolean result = save(student);
        if (result) {
            createUserForStudent(student);
        }
        return result;
    }

    @Override
    public boolean updateStudent(Student student) {
        Student existingStudent = getById(student.getId());
        if (existingStudent == null) {
            return false;
        }
        student.setTotalCredit(existingStudent.getTotalCredit());
        return updateById(student);
    }

    @Override
    public List<StudentVO> searchStudentsVO(String keyword) {
        // 这里可以通过Mapper直接实现，暂时使用现有方法转换
        List<Student> students = searchStudents(keyword);
        List<StudentVO> studentVOs = new java.util.ArrayList<>();
        for (Student student : students) {
            StudentVO vo = getStudentVOByStudentId(student.getStudentId());
            if (vo != null) {
                studentVOs.add(vo);
            }
        }
        return studentVOs;
    }

    /**
     * 为学生创建用户账号
     * @param student 学生对象
     */
    private void createUserForStudent(Student student) {
        User existingUser = userService.getByUsername(student.getStudentId());
        if (existingUser == null) {
            User user = new User();
            user.setUsername(student.getStudentId());
            user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
            user.setName(student.getName());
            user.setRole("student");
            user.setCollegeId(student.getCollegeId());
            user.setStatus(1);
            user.setStudentId(student.getStudentId());
            userService.save(user);
        }
    }

    @Override
    public List<com.daiwenhao.innovationcreditbackend.entity.dto.StudentListDTO> getStudentList() {
        List<Student> students = list();
        List<com.daiwenhao.innovationcreditbackend.entity.dto.StudentListDTO> result = new java.util.ArrayList<>();

        // 达标学分要求（默认10分）
        final double REQUIRED_CREDIT = 10.0;

        for (Student student : students) {
            com.daiwenhao.innovationcreditbackend.entity.dto.StudentListDTO dto = new com.daiwenhao.innovationcreditbackend.entity.dto.StudentListDTO();
            dto.setId(student.getId());
            dto.setStudentName(student.getName());
            dto.setStudentNo(student.getStudentId());
            dto.setCollegeId(student.getCollegeId());
            dto.setMajor(student.getMajor());
            dto.setClassName(student.getClassName());

            // 计算学生的总学分
            Double totalCredit = 0.0;
            try {
                com.daiwenhao.innovationcreditbackend.entity.dto.StudentCreditStatsDTO stats = creditStatsService.getStudentCreditStats(student.getStudentId());
                totalCredit = stats.getTotalCredit();
                dto.setTotalCredit(totalCredit);
            } catch (Exception e) {
                dto.setTotalCredit(0.0);
            }

            // 计算达标率（0-100）
            int passRate = 0;
            if (totalCredit > 0) {
                passRate = (int) Math.min(Math.round((totalCredit / REQUIRED_CREDIT) * 100), 100);
            }
            dto.setPassRate(passRate);

            // 设置年级
            if (student.getGrade() != null) {
                dto.setGrade(student.getGrade() + "级");
            }

            // 设置学院名称
            if (student.getCollegeId() != null) {
                com.daiwenhao.innovationcreditbackend.entity.College college = collegeService.getById(student.getCollegeId());
                if (college != null) {
                    dto.setCollegeName(college.getName());
                }
            }

            result.add(dto);
        }

        return result;
    }

    @Override
    public List<String> getAllGrades() {
        List<Student> students = list();
        java.util.Set<Integer> gradeSet = new java.util.HashSet<>();

        for (Student student : students) {
            if (student.getGrade() != null) {
                gradeSet.add(student.getGrade());
            }
        }

        // 转换为List并按年级从大到小排序（即最新年级在前）
        List<Integer> sortedGrades = new java.util.ArrayList<>(gradeSet);
        java.util.Collections.sort(sortedGrades, java.util.Collections.reverseOrder());

        // 添加"级"后缀
        List<String> result = new java.util.ArrayList<>();
        for (Integer grade : sortedGrades) {
            result.add(grade + "级");
        }

        return result;
    }
    
    @Override
    public List<Integer> getAllGradesRaw() {
        List<Student> students = list();
        java.util.Set<Integer> gradeSet = new java.util.HashSet<>();

        for (Student student : students) {
            if (student.getGrade() != null) {
                gradeSet.add(student.getGrade());
            }
        }

        // 转换为List并按年级从大到小排序（即最新年级在前）
        List<Integer> sortedGrades = new java.util.ArrayList<>(gradeSet);
        java.util.Collections.sort(sortedGrades, java.util.Collections.reverseOrder());

        return sortedGrades;
    }
}
