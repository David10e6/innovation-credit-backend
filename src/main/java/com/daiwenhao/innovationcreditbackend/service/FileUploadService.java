package com.daiwenhao.innovationcreditbackend.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传服务接口
 * 定义文件上传相关的业务逻辑方法
 */
public interface FileUploadService {

    /**
     * 上传文件
     * @param file 上传的文件
     * @return 文件路径
     */
    String uploadFile(MultipartFile file);
}
