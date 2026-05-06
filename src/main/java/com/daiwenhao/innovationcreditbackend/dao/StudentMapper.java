package com.daiwenhao.innovationcreditbackend.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.daiwenhao.innovationcreditbackend.entity.Student;
import com.daiwenhao.innovationcreditbackend.entity.vo.StudentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface StudentMapper extends BaseMapper<Student> {
    
    /**
     * 根据ID查询学生信息（包含学院名称）
     * @param id 学生ID
     * @return 学生信息
     */
    StudentVO selectStudentVOById(@Param("id") Long id);
    
    /**
     * 根据学号查询学生信息（包含学院名称）
     * @param studentId 学号
     * @return 学生信息
     */
    StudentVO selectStudentVOByStudentId(@Param("studentId") String studentId);
    
    /**
     * 查询所有学生信息（包含学院名称）
     * @return 学生信息列表
     */
    List<StudentVO> selectAllStudentVO();
    
    /**
     * 根据学院ID查询学生信息（包含学院名称）
     * @param collegeId 学院ID
     * @return 学生信息列表
     */
    List<StudentVO> selectStudentVOByCollegeId(@Param("collegeId") Long collegeId);
    
    /**
     * 批量查询学生信息（包含学院名称）
     * @param collegeId 学院ID
     * @param major 专业
     * @param className 班级
     * @return 学生信息列表
     */
    List<StudentVO> selectStudentVOByBatch(@Param("collegeId") Long collegeId, @Param("major") String major, @Param("className") String className);
}
