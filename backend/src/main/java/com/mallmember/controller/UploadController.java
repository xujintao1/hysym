package com.mallmember.controller;

import com.mallmember.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@Tag(name = "文件上传", description = "文件上传相关API")
@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Value("${upload.path:/app/uploads}")
    private String uploadPath;

    @Value("${upload.url-prefix:/uploads}")
    private String urlPrefix;

    @Operation(summary = "上传图片（默认接口）")
    @PostMapping
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) {
        return uploadImage(file);
    }

    @Operation(summary = "上传图片")
    @PostMapping("/image")
    public Result<Map<String, Object>> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }

        try {
            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.error("只能上传图片文件");
            }

            // 验证文件大小 (5MB)
            long maxSize = 5 * 1024 * 1024;
            if (file.getSize() > maxSize) {
                return Result.error("图片大小不能超过5MB");
            }

            // 获取原始文件名和扩展名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // 生成新文件名 (UUID + 扩展名)
            String newFilename = UUID.randomUUID().toString().replace("-", "") + extension;

            // 按日期创建子目录
            String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String relativePath = dateDir + "/" + newFilename;

            // 创建完整的文件路径
            Path uploadDir = Paths.get(uploadPath, dateDir);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // 保存文件
            Path filePath = uploadDir.resolve(newFilename);
            file.transferTo(filePath.toFile());

            // 返回文件访问URL
            String fileUrl = urlPrefix + "/" + relativePath;

            Map<String, Object> result = new HashMap<>();
            result.put("url", fileUrl);
            result.put("filename", newFilename);
            result.put("originalFilename", originalFilename);
            result.put("size", file.getSize());

            return Result.success(result);

        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    @Operation(summary = "批量上传图片")
    @PostMapping("/images")
    public Result<Map<String, Object>> uploadImages(@RequestParam("files") MultipartFile[] files) {
        if (files == null || files.length == 0) {
            return Result.error("请选择要上传的文件");
        }

        java.util.List<Map<String, Object>> uploadedFiles = new java.util.ArrayList<>();
        java.util.List<String> errors = new java.util.ArrayList<>();

        for (MultipartFile file : files) {
            try {
                Result<Map<String, Object>> result = uploadImage(file);
                if (result.getCode() == 200) {
                    uploadedFiles.add(result.getData());
                } else {
                    errors.add(file.getOriginalFilename() + ": " + result.getMessage());
                }
            } catch (Exception e) {
                errors.add(file.getOriginalFilename() + ": " + e.getMessage());
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("success", uploadedFiles);
        result.put("errors", errors);
        result.put("total", files.length);
        result.put("successCount", uploadedFiles.size());
        result.put("errorCount", errors.size());

        return Result.success(result);
    }

    @Operation(summary = "删除图片")
    @DeleteMapping("/image")
    public Result<String> deleteImage(@RequestParam("url") String url) {
        try {
            // 从URL中提取相对路径
            String relativePath = url.replace(urlPrefix + "/", "");
            Path filePath = Paths.get(uploadPath, relativePath);

            // 删除文件
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                return Result.success("删除成功");
            } else {
                return Result.error("文件不存在");
            }
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("删除失败: " + e.getMessage());
        }
    }
}
