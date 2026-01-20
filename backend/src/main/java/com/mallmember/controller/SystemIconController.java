package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mallmember.common.Result;
import com.mallmember.entity.SystemIcon;
import com.mallmember.entity.SystemIconLog;
import com.mallmember.entity.SystemIconResource;
import com.mallmember.entity.SystemIconVersion;
import com.mallmember.mapper.SystemIconLogMapper;
import com.mallmember.mapper.SystemIconResourceMapper;
import com.mallmember.mapper.SystemIconVersionMapper;
import com.mallmember.service.SystemIconService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 系统图标管理控制器
 */
@Tag(name = "系统图标管理", description = "管理小程序各个位置的图标")
@RestController
@RequestMapping("/api/system/icons")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin
public class SystemIconController {

    private final SystemIconService systemIconService;
    private final SystemIconVersionMapper versionMapper;
    private final SystemIconLogMapper logMapper;
    private final SystemIconResourceMapper resourceMapper;
    private final ObjectMapper objectMapper;

    // 图标上传目录（Docker容器中使用绝对路径）
    private static final String UPLOAD_PATH = "/app/uploads/icons/";
    // 图标访问URL前缀
    private static final String UPLOAD_URL_PREFIX = "/uploads/icons/";

    /**
     * 获取所有图标配置（分页）
     */
    @Operation(summary = "获取所有图标配置（分页）")
    @GetMapping
    public Result<Page<SystemIcon>> getAllIcons(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "50") Integer size,
            @Parameter(description = "分组筛选") @RequestParam(required = false) String group) {
        
        Page<SystemIcon> page = new Page<>(current, size);
        LambdaQueryWrapper<SystemIcon> wrapper = new LambdaQueryWrapper<>();
        
        if (group != null && !group.trim().isEmpty()) {
            wrapper.eq(SystemIcon::getIconGroup, group);
        }
        
        wrapper.orderByAsc(SystemIcon::getIconGroup)
               .orderByAsc(SystemIcon::getSortOrder);
        
        Page<SystemIcon> result = systemIconService.page(page, wrapper);
        return Result.success(result);
    }

    /**
     * 获取所有图标分组
     */
    @Operation(summary = "获取所有图标分组")
    @GetMapping("/groups")
    public Result<List<Map<String, Object>>> getIconGroups() {
        // 定义分组信息
        List<Map<String, Object>> groups = List.of(
            Map.of("key", "header", "name", "首页Header", "description", "首页顶部背景图"),
            Map.of("key", "home_nav", "name", "首页导航模块", "description", "首页顶部的功能导航图标"),
            Map.of("key", "mine_order", "name", "我的-订单状态", "description", "我的页面订单状态图标"),
            Map.of("key", "mine_menu", "name", "我的-快捷服务", "description", "我的页面快捷服务图标")
        );
        return Result.success(groups);
    }

    /**
     * 按分组获取图标配置（小程序端调用）
     */
    @Operation(summary = "按分组获取图标配置")
    @GetMapping("/group/{group}")
    public Result<List<SystemIcon>> getIconsByGroup(@PathVariable String group) {
        List<SystemIcon> icons = systemIconService.getIconsByGroup(group);
        return Result.success(icons);
    }

    /**
     * 获取所有图标配置（按分组整理，小程序端一次性获取）
     */
    @Operation(summary = "获取所有图标配置（按分组整理）")
    @GetMapping("/all")
    public Result<Map<String, List<SystemIcon>>> getAllIconsGrouped() {
        Map<String, List<SystemIcon>> result = systemIconService.getAllIconsGrouped();
        return Result.success(result);
    }

    /**
     * 根据ID获取图标详情
     */
    @Operation(summary = "获取图标详情")
    @GetMapping("/{id}")
    public Result<SystemIcon> getIconById(@PathVariable Long id) {
        SystemIcon icon = systemIconService.getById(id);
        if (icon == null) {
            return Result.error("图标不存在");
        }
        return Result.success(icon);
    }

    /**
     * 更新图标信息
     */
    @Operation(summary = "更新图标信息")
    @PutMapping("/{id}")
    public Result<String> updateIcon(@PathVariable Long id, @RequestBody SystemIcon icon) {
        icon.setId(id);
        boolean success = systemIconService.updateById(icon);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }

    /**
     * 上传图标文件
     */
    @Operation(summary = "上传图标文件")
    @PostMapping("/upload")
    public Result<Map<String, String>> uploadIcon(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "iconKey", required = false) String iconKey) {
        
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }

        // 验证文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            return Result.error("文件名不能为空");
        }
        
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        if (!extension.equals("svg") && !extension.equals("png")) {
            return Result.error("只支持SVG和PNG格式的图标");
        }

        try {
            // 创建上传目录
            Path uploadPathDir = Paths.get(UPLOAD_PATH);
            if (!Files.exists(uploadPathDir)) {
                Files.createDirectories(uploadPathDir);
            }

            // 生成唯一文件名
            String newFilename = UUID.randomUUID().toString() + "." + extension;
            Path filePath = uploadPathDir.resolve(newFilename);

            // 保存文件
            file.transferTo(filePath.toFile());

            // 生成访问URL
            String iconUrl = UPLOAD_URL_PREFIX + newFilename;

            // 如果指定了iconKey，更新数据库
            if (iconKey != null && !iconKey.trim().isEmpty()) {
                systemIconService.updateIconUrl(iconKey, iconUrl);
                log.info("图标上传成功并更新数据库: iconKey={}, url={}", iconKey, iconUrl);
                
                // 更新版本号，使小程序缓存失效
                updateIconVersion("上传图标: " + iconKey);
            }

            Map<String, String> result = new HashMap<>();
            result.put("url", iconUrl);
            result.put("filename", newFilename);
            result.put("originalFilename", originalFilename);

            return Result.success(result);

        } catch (IOException e) {
            log.error("图标上传失败", e);
            return Result.error("图标上传失败：" + e.getMessage());
        }
    }

    /**
     * 批量更新图标状态
     */
    @Operation(summary = "批量更新图标状态")
    @PutMapping("/batch-status")
    public Result<String> batchUpdateStatus(
            @RequestBody Map<String, Object> params) {
        
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) params.get("ids");
        Integer status = (Integer) params.get("status");

        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要更新的图标");
        }

        for (Long id : ids) {
            SystemIcon icon = new SystemIcon();
            icon.setId(id);
            icon.setIsActive(status);
            systemIconService.updateById(icon);
        }

        return Result.success("批量更新成功");
    }

    /**
     * 重置图标为默认
     */
    @Operation(summary = "重置图标为默认")
    @PostMapping("/{id}/reset")
    public Result<String> resetIcon(@PathVariable Long id) {
        SystemIcon icon = systemIconService.getById(id);
        if (icon == null) {
            return Result.error("图标不存在");
        }

        // 将iconUrl设置为null，使用默认图标
        icon.setIconUrl(null);
        systemIconService.updateById(icon);

        return Result.success("已重置为默认图标");
    }

    // ==================== 草稿与发布接口 ====================

    /**
     * 保存图标为草稿（从资源库选择图标）
     */
    @Operation(summary = "保存图标为草稿")
    @PostMapping("/{id}/draft")
    public Result<String> saveDraft(
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        
        SystemIcon icon = systemIconService.getById(id);
        if (icon == null) {
            return Result.error("图标不存在");
        }
        
        String resourceUrl = params.get("resourceUrl");
        if (resourceUrl == null || resourceUrl.isEmpty()) {
            return Result.error("请选择资源库中的图标");
        }
        
        // 保存为草稿
        icon.setDraftIconUrl(resourceUrl);
        icon.setHasDraft(1);
        systemIconService.updateById(icon);
        
        log.info("保存图标草稿: iconKey={}, draftUrl={}", icon.getIconKey(), resourceUrl);
        return Result.success("已保存为草稿");
    }

    /**
     * 取消草稿
     */
    @Operation(summary = "取消草稿")
    @DeleteMapping("/{id}/draft")
    public Result<String> cancelDraft(@PathVariable Long id) {
        SystemIcon icon = systemIconService.getById(id);
        if (icon == null) {
            return Result.error("图标不存在");
        }
        
        icon.setDraftIconUrl(null);
        icon.setHasDraft(0);
        systemIconService.updateById(icon);
        
        return Result.success("已取消草稿");
    }

    /**
     * 获取草稿统计
     */
    @Operation(summary = "获取草稿统计")
    @GetMapping("/draft/stats")
    public Result<Map<String, Object>> getDraftStats() {
        LambdaQueryWrapper<SystemIcon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemIcon::getHasDraft, 1);
        long draftCount = systemIconService.count(wrapper);
        
        Map<String, Object> result = new HashMap<>();
        result.put("draftCount", draftCount);
        result.put("hasDraft", draftCount > 0);
        
        return Result.success(result);
    }

    /**
     * 发布所有草稿
     */
    @Operation(summary = "发布所有草稿")
    @PostMapping("/publish")
    public Result<String> publishDrafts(
            @RequestBody Map<String, String> params,
            HttpServletRequest request) {
        
        String versionNote = params.getOrDefault("note", "发布图标更新");
        
        // 查找所有有草稿的图标
        LambdaQueryWrapper<SystemIcon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemIcon::getHasDraft, 1);
        List<SystemIcon> drafts = systemIconService.list(wrapper);
        
        if (drafts.isEmpty()) {
            return Result.error("没有待发布的草稿");
        }
        
        // 获取当前版本
        LambdaQueryWrapper<SystemIconVersion> versionWrapper = new LambdaQueryWrapper<>();
        versionWrapper.orderByDesc(SystemIconVersion::getCreateTime).last("LIMIT 1");
        SystemIconVersion currentVersion = versionMapper.selectOne(versionWrapper);
        String currentVersionStr = currentVersion != null ? currentVersion.getVersion() : "v1.0.0";
        
        // 应用草稿
        StringBuilder updateContent = new StringBuilder();
        StringBuilder iconNames = new StringBuilder();
        for (SystemIcon icon : drafts) {
            String draftUrl = icon.getDraftIconUrl();
            icon.setIconUrl(draftUrl);
            icon.setDraftIconUrl(null);
            icon.setHasDraft(0);
            systemIconService.updateById(icon);
            updateContent.append(icon.getIconName()).append(", ");
            iconNames.append(icon.getIconName()).append(", ");
        }
        // 去除末尾逗号
        String iconNameList = iconNames.length() > 2 ? iconNames.substring(0, iconNames.length() - 2) : iconNames.toString();
        
        // 更新资源启用状态：将当前版本使用的所有资源标记为已启用
        updateResourceStatusFromCurrentIcons();
        
        // 创建新版本
        String newVersion = generateNewVersion(currentVersionStr);
        SystemIconVersion newVersionRecord = new SystemIconVersion();
        newVersionRecord.setVersion(newVersion);
        newVersionRecord.setUpdateContent(versionNote + " - 更新图标: " + updateContent.toString());
        newVersionRecord.setOperator("admin");
        newVersionRecord.setOperationType("update");
        newVersionRecord.setIsCurrent(1);
        newVersionRecord.setIconSnapshot(createIconSnapshot());
        
        // 将旧版本设为非当前
        versionMapper.update(null, new LambdaUpdateWrapper<SystemIconVersion>()
            .set(SystemIconVersion::getIsCurrent, 0)
            .eq(SystemIconVersion::getIsCurrent, 1));
        
        versionMapper.insert(newVersionRecord);
        
        // 记录日志（包含图标名称列表）
        saveOperationLog("publish", null, iconNameList, currentVersionStr, newVersion, 
            versionNote + " - 发布 " + drafts.size() + " 个图标: " + iconNameList, request);
        
        log.info("发布图标草稿: count={}, version={}", drafts.size(), newVersion);
        return Result.success("发布成功，版本号: " + newVersion);
    }

    // ==================== 小程序端接口（公开） ====================

    /**
     * 获取当前图标配置版本（小程序启动时调用）
     */
    @Operation(summary = "获取图标配置版本")
    @GetMapping("/version")
    public Result<Map<String, Object>> getIconVersion() {
        // 获取最新版本
        LambdaQueryWrapper<SystemIconVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SystemIconVersion::getCreateTime).last("LIMIT 1");
        SystemIconVersion latestVersion = versionMapper.selectOne(wrapper);
        
        Map<String, Object> result = new HashMap<>();
        result.put("version", latestVersion != null ? latestVersion.getVersion() : "v1.0.0");
        result.put("updateTime", latestVersion != null ? latestVersion.getCreateTime() : null);
        
        return Result.success(result);
    }

    /**
     * 获取小程序端图标配置（完整配置，用于缓存）
     */
    @Operation(summary = "获取小程序端图标配置")
    @GetMapping("/miniprogram")
    public Result<Map<String, Object>> getMiniprogramIcons() {
        // 获取所有启用的图标
        List<SystemIcon> icons = systemIconService.getAllActiveIcons();
        
        // 按分组整理
        Map<String, List<SystemIcon>> groupedIcons = systemIconService.getAllIconsGrouped();
        
        // 获取当前版本
        LambdaQueryWrapper<SystemIconVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SystemIconVersion::getCreateTime).last("LIMIT 1");
        SystemIconVersion latestVersion = versionMapper.selectOne(wrapper);
        
        Map<String, Object> result = new HashMap<>();
        result.put("version", latestVersion != null ? latestVersion.getVersion() : "v1.0.0");
        result.put("icons", groupedIcons);
        result.put("total", icons.size());
        
        return Result.success(result);
    }

    /**
     * 更新图标属性配置
     */
    @Operation(summary = "更新图标属性配置")
    @PutMapping("/{id}/attributes")
    public Result<String> updateIconAttributes(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params) {
        
        SystemIcon icon = systemIconService.getById(id);
        if (icon == null) {
            return Result.error("图标不存在");
        }

        // 更新属性
        if (params.containsKey("attributes")) {
            icon.setAttributes(params.get("attributes").toString());
        }
        if (params.containsKey("iconName")) {
            icon.setIconName(params.get("iconName").toString());
        }
        if (params.containsKey("linkUrl")) {
            icon.setLinkUrl(params.get("linkUrl") != null ? params.get("linkUrl").toString() : null);
        }
        if (params.containsKey("linkType")) {
            icon.setLinkType(params.get("linkType") != null ? params.get("linkType").toString() : "page");
        }
        
        systemIconService.updateById(icon);
        
        // 更新版本号
        updateIconVersion("更新图标: " + icon.getIconName());

        return Result.success("属性更新成功");
    }

    // ==================== 版本管理接口 ====================

    /**
     * 获取版本历史列表
     */
    @Operation(summary = "获取版本历史列表")
    @GetMapping("/versions")
    public Result<Page<SystemIconVersion>> getVersionHistory(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Page<SystemIconVersion> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SystemIconVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SystemIconVersion::getCreateTime);
        
        Page<SystemIconVersion> result = versionMapper.selectPage(pageParam, wrapper);
        return Result.success(result);
    }

    /**
     * 获取指定版本详情
     */
    @Operation(summary = "获取指定版本详情")
    @GetMapping("/versions/{id}")
    public Result<Map<String, Object>> getVersionDetail(@PathVariable Long id) {
        SystemIconVersion version = versionMapper.selectById(id);
        if (version == null) {
            return Result.error("版本不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("version", version);
        
        // 解析快照
        if (version.getIconSnapshot() != null) {
            try {
                List<Map<String, Object>> snapshot = objectMapper.readValue(
                    version.getIconSnapshot(), 
                    new TypeReference<List<Map<String, Object>>>() {}
                );
                result.put("snapshot", snapshot);
            } catch (JsonProcessingException e) {
                log.error("解析版本快照失败", e);
            }
        }
        
        return Result.success(result);
    }

    /**
     * 回退到指定版本
     */
    @Operation(summary = "回退到指定版本")
    @PostMapping("/versions/{id}/rollback")
    public Result<String> rollbackToVersion(
            @PathVariable Long id,
            @RequestBody Map<String, String> params,
            HttpServletRequest request) {
        
        SystemIconVersion targetVersion = versionMapper.selectById(id);
        if (targetVersion == null) {
            return Result.error("目标版本不存在");
        }
        
        String reason = params.getOrDefault("reason", "版本回退");
        
        // 获取当前版本
        LambdaQueryWrapper<SystemIconVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SystemIconVersion::getCreateTime).last("LIMIT 1");
        SystemIconVersion currentVersion = versionMapper.selectOne(wrapper);
        String currentVersionStr = currentVersion != null ? currentVersion.getVersion() : "v1.0.0";
        
        // 如果目标版本有快照，恢复快照
        if (targetVersion.getIconSnapshot() != null) {
            try {
                List<Map<String, Object>> snapshot = objectMapper.readValue(
                    targetVersion.getIconSnapshot(), 
                    new TypeReference<List<Map<String, Object>>>() {}
                );
                
                // 恢复每个图标配置
                for (Map<String, Object> iconData : snapshot) {
                    Long iconId = Long.valueOf(iconData.get("id").toString());
                    SystemIcon icon = systemIconService.getById(iconId);
                    if (icon != null) {
                        icon.setIconUrl(iconData.get("iconUrl") != null ? iconData.get("iconUrl").toString() : null);
                        icon.setIconName(iconData.get("iconName") != null ? iconData.get("iconName").toString() : icon.getIconName());
                        systemIconService.updateById(icon);
                    }
                }
                
                log.info("版本回退成功: {} -> {}", currentVersionStr, targetVersion.getVersion());
            } catch (JsonProcessingException e) {
                log.error("解析版本快照失败", e);
                return Result.error("回退失败：快照解析错误");
            }
        }
        
        // 创建回退版本记录
        String newVersion = generateNewVersion(currentVersionStr);
        SystemIconVersion rollbackRecord = new SystemIconVersion();
        rollbackRecord.setVersion(newVersion);
        rollbackRecord.setUpdateContent("回退到版本 " + targetVersion.getVersion() + "：" + reason);
        rollbackRecord.setOperator("admin");
        rollbackRecord.setOperationType("rollback");
        rollbackRecord.setIsCurrent(1);
        
        // 保存当前图标配置快照
        rollbackRecord.setIconSnapshot(createIconSnapshot());
        
        // 将旧版本设为非当前
        versionMapper.update(null, new LambdaUpdateWrapper<SystemIconVersion>()
            .set(SystemIconVersion::getIsCurrent, 0)
            .eq(SystemIconVersion::getIsCurrent, 1));
        
        versionMapper.insert(rollbackRecord);
        
        // 更新资源启用状态
        updateResourceStatusFromCurrentIcons();
        
        // 记录操作日志
        saveOperationLog("rollback", null, null, currentVersionStr, newVersion, 
            "回退到版本 " + targetVersion.getVersion() + "：" + reason, request);
        
        return Result.success("已回退到版本 " + targetVersion.getVersion());
    }

    // ==================== 操作日志接口 ====================

    /**
     * 获取操作日志列表
     */
    @Operation(summary = "获取操作日志列表")
    @GetMapping("/logs")
    public Result<Page<SystemIconLog>> getOperationLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String operationType) {
        
        Page<SystemIconLog> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SystemIconLog> wrapper = new LambdaQueryWrapper<>();
        
        if (operationType != null && !operationType.isEmpty()) {
            wrapper.eq(SystemIconLog::getOperationType, operationType);
        }
        wrapper.orderByDesc(SystemIconLog::getCreateTime);
        
        Page<SystemIconLog> result = logMapper.selectPage(pageParam, wrapper);
        return Result.success(result);
    }

    // ==================== 私有方法 ====================

    /**
     * 生成新版本号
     */
    private String generateNewVersion(String currentVersion) {
        String[] parts = currentVersion.replace("v", "").split("\\.");
        int patch = Integer.parseInt(parts[2]) + 1;
        return String.format("v%s.%s.%d", parts[0], parts[1], patch);
    }

    /**
     * 创建当前图标配置快照
     */
    private String createIconSnapshot() {
        try {
            List<SystemIcon> icons = systemIconService.getAllActiveIcons();
            return objectMapper.writeValueAsString(icons);
        } catch (JsonProcessingException e) {
            log.error("创建图标快照失败", e);
            return null;
        }
    }

    /**
     * 保存操作日志
     */
    private void saveOperationLog(String operationType, String iconKey, String iconName,
            String versionBefore, String versionAfter, String detail, HttpServletRequest request) {
        SystemIconLog logRecord = new SystemIconLog();
        logRecord.setOperationType(operationType);
        logRecord.setIconKey(iconKey);
        logRecord.setIconName(iconName);
        logRecord.setVersionBefore(versionBefore);
        logRecord.setVersionAfter(versionAfter);
        logRecord.setDetail(detail);
        logRecord.setOperator("admin");
        logRecord.setOperatorIp(request != null ? getClientIp(request) : null);
        logRecord.setCreateTime(LocalDateTime.now());
        logMapper.insert(logRecord);
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    /**
     * 更新图标配置版本
     */
    private void updateIconVersion(String updateContent) {
        // 获取当前版本号
        LambdaQueryWrapper<SystemIconVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SystemIconVersion::getCreateTime).last("LIMIT 1");
        SystemIconVersion latestVersion = versionMapper.selectOne(wrapper);
        
        // 生成新版本号
        String currentVersion = latestVersion != null ? latestVersion.getVersion() : "v1.0.0";
        String newVersion = generateNewVersion(currentVersion);
        
        // 将旧版本设为非当前
        versionMapper.update(null, new LambdaUpdateWrapper<SystemIconVersion>()
            .set(SystemIconVersion::getIsCurrent, 0)
            .eq(SystemIconVersion::getIsCurrent, 1));
        
        // 插入新版本记录（包含快照）
        SystemIconVersion newVersionRecord = new SystemIconVersion();
        newVersionRecord.setVersion(newVersion);
        newVersionRecord.setUpdateContent(updateContent);
        newVersionRecord.setOperator("admin");
        newVersionRecord.setOperationType("update");
        newVersionRecord.setIsCurrent(1);
        newVersionRecord.setIconSnapshot(createIconSnapshot());
        versionMapper.insert(newVersionRecord);
        
        log.info("图标配置版本更新: {} -> {}", currentVersion, newVersion);
    }

    /**
     * 更新资源启用状态：将当前所有图标使用的资源标记为已启用，其他资源标记为未启用
     */
    private void updateResourceStatusFromCurrentIcons() {
        // 先将所有资源设为未启用
        resourceMapper.update(null, new LambdaUpdateWrapper<SystemIconResource>()
            .set(SystemIconResource::getStatus, 0));
        
        // 获取当前所有图标配置
        List<SystemIcon> allIcons = systemIconService.list();
        
        // 遍历每个图标，将使用的资源标记为已启用
        for (SystemIcon icon : allIcons) {
            if (icon.getIconUrl() != null && !icon.getIconUrl().isEmpty()) {
                resourceMapper.update(null, new LambdaUpdateWrapper<SystemIconResource>()
                    .set(SystemIconResource::getStatus, 1)
                    .eq(SystemIconResource::getFileUrl, icon.getIconUrl()));
            }
        }
        
        log.info("资源启用状态已更新，当前使用的资源已启用");
    }
}
