package com.daiwenhao.innovationcreditbackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.daiwenhao.innovationcreditbackend.entity.Student;
import com.daiwenhao.innovationcreditbackend.entity.vo.StudentVO;

import java.util.List;

public interface StudentService extends IService<Student> {

    List<Student> getByCollege(Long collegeId);
    List<Student> getByMajor(String major);
    List<Student> getByClass(String className);
    List<Student> batchQuery(Long collegeId, String major, String className);
    Student getByStudentId(String studentId);
    
    // 根据关键词搜索学生
    List<Student> searchStudents(String keyword);
    
    // 返回StudentVO的方法
    StudentVO getStudentVOById(Long id);
    StudentVO getStudentVOByStudentId(String studentId);
    List<StudentVO> getAllStudentVO();
    List<StudentVO> getStudentVOByCollegeId(Long collegeId);
    List<StudentVO> batchQueryStudentVO(Long collegeId, String major, String className);
    
    // 返回按班级分组的学生列表
    List<com.daiwenhao.innovationcreditbackend.entity.dto.ClassStudentGroupDTO> getStudentsByClassGroup(Long collegeId);
    
    // 获取学院所有班级
    List<String> getCollegeClasses(Long collegeId);

    // 获取学院所有年级
    List<Integer> getCollegeGrades(Long collegeId);

    // 获取学院某年级的所有班级
    List<String> getCollegeClassesByGrade(Long collegeId, Integer grade);

    // 按年级和班级获取学生列表
    List<Student> getStudentsByGradeAndClass(Long collegeId, Integer grade, String className);
    
    /**
     * 更新学生学分
     * @param studentId 学生学号
     * @param credit 学分值
     * @return 是否更新成功
     */
    boolean updateStudentCredit(String studentId, Double credit);
    
    /**
     * 按班级获取学生列表
     * @return 按班级分组的学生列表
     */
    java.util.Map<String, java.util.List<Student>> getStudentsByClass();
    
    /**
     * 保存学生信息，自动同步到用户表
     * @param student 学生信息
     * @return 是否保存成功
     */
    boolean saveStudentWithUser(Student student);
    
    /**
     * 更新学生信息
     * @param student 学生信息
     * @return 是否更新成功
     */
    boolean updateStudent(Student student);
    
    /**
     * 按关键词搜索学生（返回StudentVO）
     * @param keyword 搜索关键词
     * @return 学生列表
     */
    List<StudentVO> searchStudentsVO(String keyword);

    /**
     * 获取学生列表（返回StudentListDTO）
     * @return 学生列表
     */
    List<com.daiwenhao.innovationcreditbackend.entity.dto.StudentListDTO> getStudentList();

    /**
     * 获取所有年级列表（带"级"后缀）
     * @return 年级列表，如 ["2021级", "2022级", ...]
     */
    List<String> getAllGrades();
    
    /**
     * 获取所有年级列表（不带"级"后缀）
     * @return 年级列表，如 ["2021", "2022", ...]
     */
    List<Integer> getAllGradesRaw();
}
