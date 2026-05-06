package com.daiwenhao.innovationcreditbackend.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * Excel导入服务接口
 * 定义通用的Excel导入功能，支持不同业务模块的调用
 */
public interface ExcelImportService {

    /**
     * 导入Excel文件数据
     * @param file Excel文件
     * @param importType 导入类型（student: 学生信息, participant: 活动参与者）
     * @param params 额外参数（如活动ID等）
     * @return 导入结果，包含成功数量、失败数量和错误信息
     */
    Map<String, Object> importExcel(MultipartFile file, String importType, Map<String, Object> params);

    /**
     * 验证Excel文件
     * @param file Excel文件
     * @return 验证结果，true表示验证通过
     */
    boolean validateExcel(MultipartFile file);

    /**
     * 解析Excel文件预览数据
     * @param file Excel文件
     * @return 预览数据列表
     */
    List<Map<String, Object>> parseExcelPreview(MultipartFile file);
}
