package com.daiwenhao.innovationcreditbackend.service.impl;

import com.daiwenhao.innovationcreditbackend.service.FileUploadService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传服务实现类
 * 负责处理文件上传相关的业务逻辑，包括文件存储和路径管理
 */
@Service
public class FileUploadServiceImpl implements FileUploadService {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    // 文件存储路径
    private static final String UPLOAD_DIR = "D:\\uploads\\proof\\";
    // Redis缓存键前缀
    private static final String FILE_PATH_PREFIX = "file:path:";

    @Override
    public String uploadFile(MultipartFile file) {
        // 检查文件是否为空
        if (file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }

        // 确保上传目录存在
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            boolean created = uploadDir.mkdirs();
            if (!created) {
                throw new RuntimeException("无法创建上传目录");
            }
        }

        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf('.')) : ".file";
        String fileName = UUID.randomUUID().toString() + extension;

        // 构建文件路径
        String filePath = UPLOAD_DIR + fileName;
        String relativePath = "/uploads/proof/" + fileName;

        try {
            // 保存文件到本地
            file.transferTo(new File(filePath));

            // 将文件路径缓存到Redis，提高性能
            try {
                redisTemplate.opsForValue().set(FILE_PATH_PREFIX + fileName, relativePath);
            } catch (Exception e) {
                // Redis缓存失败不影响文件上传
                System.out.println("Redis缓存文件路径失败: " + e.getMessage());
            }

            return relativePath;
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }
}
