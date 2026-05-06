package com.daiwenhao.innovationcreditbackend.controller;

import com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO;
import com.daiwenhao.innovationcreditbackend.service.FileUploadService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;

/**
 * 文件上传控制器
 * 负责处理文件上传相关的HTTP请求
 */
@RestController
@RequestMapping({"/file-upload", "/api/file-upload"})
public class FileUploadController {

    @Resource
    private FileUploadService fileUploadService;

    /**
     * 上传文件
     * @param file 上传的文件
     * @return 上传结果，包含文件路径
     */
    @PostMapping("/upload")
    public ResponseVO uploadFile(@RequestParam("file") MultipartFile file) {
        String filePath = fileUploadService.uploadFile(file);
        return ResponseVO.success(filePath);
    }
}
