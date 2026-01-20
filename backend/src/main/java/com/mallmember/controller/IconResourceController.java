package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.entity.SystemIconResource;
import com.mallmember.mapper.SystemIconResourceMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 图标资源库控制器
 */
@Tag(name = "图标资源库", description = "管理图标资源（上传、分类、搜索）")
@RestController
@RequestMapping("/api/system/icon-resources")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin
public class IconResourceController {

    private final SystemIconResourceMapper resourceMapper;

    // 图标上传目录
    private static final String UPLOAD_PATH = "/app/uploads/icons/";
    private static final String UPLOAD_URL_PREFIX = "/uploads/icons/";
    // 最大文件大小：普通图标20KB，Header背景图500KB
    private static final long MAX_ICON_SIZE = 20 * 1024;
    private static final long MAX_HEADER_SIZE = 500 * 1024;

    /**
     * 获取资源库分类列表
     */
    @Operation(summary = "获取资源库分类列表")
    @GetMapping("/categories")
    public Result<List<Map<String, Object>>> getCategories() {
        List<Map<String, Object>> categories = List.of(
            Map.of("key", "header", "name", "首页Header", "description", "首页顶部背景图"),
            Map.of("key", "home_nav", "name", "首页导航", "description", "首页金刚区导航图标"),
            Map.of("key", "home_banner", "name", "首页轮播", "description", "首页轮播图标/按钮"),
            Map.of("key", "mine_order", "name", "我的-订单状态", "description", "我的页面订单状态图标"),
            Map.of("key", "mine_menu", "name", "我的-快捷服务", "description", "我的页面快捷服务图标"),
            Map.of("key", "marketing", "name", "营销活动", "description", "促销、秒杀、优惠券等营销图标"),
            Map.of("key", "member", "name", "会员中心", "description", "会员等级、积分、权益等图标"),
            Map.of("key", "shop", "name", "店铺相关", "description", "店铺、商品、订单等图标"),
            Map.of("key", "common", "name", "通用图标", "description", "搜索、返回、分享等通用图标")
        );
        return Result.success(categories);
    }

    /**
     * 获取资源库列表（分页+筛选）
     */
    @Operation(summary = "获取资源库列表")
    @GetMapping
    public Result<Page<SystemIconResource>> getResources(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        
        Page<SystemIconResource> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SystemIconResource> wrapper = new LambdaQueryWrapper<>();
        
        if (category != null && !category.isEmpty()) {
            wrapper.eq(SystemIconResource::getCategory, category);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                .like(SystemIconResource::getIconName, keyword)
                .or().like(SystemIconResource::getTags, keyword)
            );
        }
        if (status != null) {
            wrapper.eq(SystemIconResource::getStatus, status);
        }
        wrapper.orderByDesc(SystemIconResource::getCreateTime);
        
        Page<SystemIconResource> result = resourceMapper.selectPage(pageParam, wrapper);
        return Result.success(result);
    }

    /**
     * 上传图标到资源库
     */
    @Operation(summary = "上传图标到资源库")
    @PostMapping("/upload")
    public Result<SystemIconResource> uploadResource(
            @RequestParam("file") MultipartFile file,
            @RequestParam("iconName") String iconName,
            @RequestParam("category") String category,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestParam(value = "remark", required = false) String remark) {
        
        // 1. 文件校验
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }
        
        // 根据类型判断文件大小限制：header背景图500KB，其他20KB
        boolean isHeader = "header".equals(category);
        long maxSize = isHeader ? MAX_HEADER_SIZE : MAX_ICON_SIZE;
        String maxSizeDesc = isHeader ? "500KB" : "20KB";
        
        // 文件大小校验
        if (file.getSize() > maxSize) {
            return Result.error("文件大小不能超过" + maxSizeDesc);
        }
        
        // 文件类型校验
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            return Result.error("文件名不能为空");
        }
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        
        // Header背景图支持JPG/PNG，普通图标支持SVG/PNG
        if (isHeader) {
            if (!extension.equals("jpg") && !extension.equals("jpeg") && !extension.equals("png")) {
                return Result.error("Header背景图只支持JPG和PNG格式");
            }
        } else {
            if (!extension.equals("svg") && !extension.equals("png")) {
                return Result.error("图标只支持SVG和PNG格式");
            }
        }
        
        // 必填字段校验
        if (iconName == null || iconName.trim().isEmpty()) {
            return Result.error("图标名称不能为空");
        }
        if (category == null || category.trim().isEmpty()) {
            return Result.error("所属分类不能为空");
        }
        
        try {
            // 2. 保存文件
            Path uploadPathDir = Paths.get(UPLOAD_PATH);
            if (!Files.exists(uploadPathDir)) {
                Files.createDirectories(uploadPathDir);
            }
            
            String newFilename = UUID.randomUUID().toString() + "." + extension;
            Path filePath = uploadPathDir.resolve(newFilename);
            file.transferTo(filePath.toFile());
            
            String fileUrl = UPLOAD_URL_PREFIX + newFilename;
            
            // 3. 保存到数据库
            SystemIconResource resource = new SystemIconResource();
            resource.setIconName(iconName.trim());
            resource.setCategory(category.trim());
            resource.setFileUrl(fileUrl);
            resource.setFileType(extension);
            resource.setFileSize((int) file.getSize());
            resource.setOriginalName(originalFilename);
            resource.setTags(tags);
            resource.setRemark(remark);
            resource.setStatus(0); // 默认未启用
            
            resourceMapper.insert(resource);
            
            log.info("图标上传成功: name={}, url={}", iconName, fileUrl);
            return Result.success(resource);
            
        } catch (IOException e) {
            log.error("图标上传失败", e);
            return Result.error("上传失败：" + e.getMessage());
        }
    }

    /**
     * 更新资源信息
     */
    @Operation(summary = "更新资源信息")
    @PutMapping("/{id}")
    public Result<String> updateResource(
            @PathVariable Long id,
            @RequestBody SystemIconResource resource) {
        
        SystemIconResource existing = resourceMapper.selectById(id);
        if (existing == null) {
            return Result.error("资源不存在");
        }
        
        // 只更新允许修改的字段
        existing.setIconName(resource.getIconName());
        existing.setCategory(resource.getCategory());
        existing.setTags(resource.getTags());
        existing.setRemark(resource.getRemark());
        
        resourceMapper.updateById(existing);
        return Result.success("更新成功");
    }

    /**
     * 更新资源信息（含文件）
     */
    @Operation(summary = "更新资源信息（含文件）")
    @PutMapping("/{id}/with-file")
    public Result<?> updateResourceWithFile(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam("iconName") String iconName,
            @RequestParam("category") String category,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestParam(value = "remark", required = false) String remark) {
        
        SystemIconResource existing = resourceMapper.selectById(id);
        if (existing == null) {
            return Result.error("资源不存在");
        }
        
        try {
            // 验证文件
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
            
            if (!extension.equals("svg") && !extension.equals("png")) {
                return Result.error("只支持 SVG 和 PNG 格式");
            }
            
            if (file.getSize() > 20 * 1024) {
                return Result.error("文件大小不能超过 20KB");
            }
            
            // 保存新文件
            Path uploadPathDir = Paths.get(UPLOAD_PATH);
            if (!Files.exists(uploadPathDir)) {
                Files.createDirectories(uploadPathDir);
            }
            
            String newFilename = UUID.randomUUID().toString() + "." + extension;
            Path filePath = uploadPathDir.resolve(newFilename);
            file.transferTo(filePath.toFile());
            
            String fileUrl = UPLOAD_URL_PREFIX + newFilename;
            
            // 更新数据库
            existing.setIconName(iconName.trim());
            existing.setCategory(category.trim());
            existing.setFileUrl(fileUrl);
            existing.setFileType(extension);
            existing.setFileSize((int) file.getSize());
            existing.setOriginalName(originalFilename);
            existing.setTags(tags);
            existing.setRemark(remark);
            
            resourceMapper.updateById(existing);
            
            log.info("图标更新成功: id={}, name={}, url={}", id, iconName, fileUrl);
            return Result.success("更新成功");
            
        } catch (IOException e) {
            log.error("图标更新失败", e);
            return Result.error("更新失败：" + e.getMessage());
        }
    }

    /**
     * 更新资源状态
     */
    @Operation(summary = "更新资源状态")
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        
        SystemIconResource resource = resourceMapper.selectById(id);
        if (resource == null) {
            return Result.error("资源不存在");
        }
        
        resource.setStatus(status);
        resourceMapper.updateById(resource);
        
        return Result.success(status == 1 ? "已启用" : "已禁用");
    }

    /**
     * 删除资源
     */
    @Operation(summary = "删除资源")
    @DeleteMapping("/{id}")
    public Result<String> deleteResource(@PathVariable Long id) {
        SystemIconResource resource = resourceMapper.selectById(id);
        if (resource == null) {
            return Result.error("资源不存在");
        }
        
        // 检查是否被使用（这里简化处理，实际应检查是否关联到图标配置）
        if (resource.getStatus() == 1) {
            return Result.error("已启用的资源不能删除，请先禁用");
        }
        
        resourceMapper.deleteById(id);
        log.info("删除图标资源: id={}, name={}", id, resource.getIconName());
        
        return Result.success("删除成功");
    }

    /**
     * 获取资源统计
     */
    @Operation(summary = "获取资源统计")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        // 总数
        long total = resourceMapper.selectCount(null);
        
        // 已启用数
        long enabled = resourceMapper.selectCount(
            new LambdaQueryWrapper<SystemIconResource>().eq(SystemIconResource::getStatus, 1)
        );
        
        // 按分类统计
        // 简化实现，返回基础统计
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("enabled", enabled);
        stats.put("disabled", total - enabled);
        
        return Result.success(stats);
    }
}
