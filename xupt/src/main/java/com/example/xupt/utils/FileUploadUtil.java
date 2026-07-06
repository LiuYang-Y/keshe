package com.example.xupt.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * 文件上传工具类
 */
@Component
public class FileUploadUtil {

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.upload.url}")
    private String uploadUrl;

    /**
     * 上传文件
     * @param file 文件
     * @param dirName 目录名称
     * @return 文件访问URL
     * @throws IOException IO异常
     */
    public String uploadFile(MultipartFile file, String dirName) throws IOException {
        // 获取文件原始名称
        String originalFilename = file.getOriginalFilename();
        
        // 获取文件后缀
        String suffix = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        
        // 生成新的文件名
        String fileName = UUID.randomUUID().toString().replaceAll("-", "") + suffix;
        
        // 按日期生成目录
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String datePath = sdf.format(new Date());
        
        // 创建目录
        String targetDir = uploadPath + "/" + dirName + "/" + datePath;
        File dir = new File(targetDir);
        if (!dir.exists()) {
            if (!dir.mkdirs()) {
                throw new IOException("创建目录失败: " + targetDir);
            }
        }
        
        // 创建目标文件
        File targetFile = new File(targetDir + "/" + fileName);
        
        // 保存文件
        file.transferTo(targetFile);
        
        // 返回文件URL
        return uploadUrl + "/" + dirName + "/" + datePath + "/" + fileName;
    }
} 