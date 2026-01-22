package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.context.UserContext;
import com.mallmember.entity.Announcement;
import com.mallmember.entity.AnnouncementRead;
import com.mallmember.entity.MemberUser;
import com.mallmember.mapper.AnnouncementMapper;
import com.mallmember.mapper.AnnouncementReadMapper;
import com.mallmember.mapper.MemberUserMapper;
import com.mallmember.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 公告控制器
 */
@Slf4j
@Tag(name = "公告管理", description = "公告相关API")
@RestController
@RequestMapping("/api/announcement")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementMapper announcementMapper;
    private final AnnouncementReadMapper announcementReadMapper;
    private final MemberUserMapper memberUserMapper;
    private final JwtUtil jwtUtil;

    // ==================== 小程序端API ====================

    @Operation(summary = "公告列表（小程序）- 含已读状态")
    @GetMapping("/list")
    public Result<Map<String, Object>> getAnnouncementList(
            HttpServletRequest request,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String targetType,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        // 由于此接口被排除在JWT拦截器之外（公开访问），需要手动解析Token获取userId
        Long userId = getUserIdFromRequest(request);
        
        Page<Announcement> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getStatus, 1)
               .eq(Announcement::getDeleted, 0);

        if (category != null && !category.isEmpty()) {
            wrapper.eq(Announcement::getCategory, category);
        }
        
        // 关键词搜索（标题或内容）
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Announcement::getTitle, keyword)
                             .or()
                             .like(Announcement::getContent, keyword));
        }
        
        // 根据targetType筛选：USER-用户端 MERCHANT-商户端 ALL-全部
        if (targetType != null && !targetType.isEmpty()) {
            wrapper.and(w -> w.eq(Announcement::getTargetType, targetType)
                             .or()
                             .eq(Announcement::getTargetType, "ALL"));
        }

        wrapper.orderByDesc(Announcement::getIsTop)
               .orderByDesc(Announcement::getPublishTime);

        Page<Announcement> result = announcementMapper.selectPage(pageParam, wrapper);

        // 获取用户已读的公告ID列表
        Set<Long> readIds = Set.of();
        if (userId != null) {
            List<Long> readList = announcementReadMapper.selectReadAnnouncementIds(userId);
            readIds = readList != null ? readList.stream().collect(Collectors.toSet()) : Set.of();
        }

        // 构建返回数据，添加已读状态
        List<Map<String, Object>> records = new java.util.ArrayList<>();
        for (Announcement ann : result.getRecords()) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", ann.getId());
            item.put("title", ann.getTitle());
            item.put("content", ann.getContent());
            item.put("coverImage", ann.getCoverImage());
            item.put("category", ann.getCategory());
            item.put("isTop", ann.getIsTop());
            item.put("viewCount", ann.getViewCount());
            item.put("publishTime", ann.getPublishTime() != null ? ann.getPublishTime().toString().replace("T", " ") : null);
            item.put("isRead", readIds.contains(ann.getId())); // 已读状态
            records.add(item);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("list", records);  // 改为list字段，与小程序保持一致
        data.put("total", result.getTotal());
        data.put("hasMore", result.getTotal() > (long) page * size);  // 添加hasMore字段

        return Result.success(data);
    }

    @Operation(summary = "公告详情（小程序）- 自动标记已读")
    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> getAnnouncementDetail(@PathVariable Long id) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null || announcement.getDeleted() == 1 || announcement.getStatus() == 0) {
            return Result.error("公告不存在或已下架");
        }

        Long userId = UserContext.getUserId();
        
        // 增加阅读量
        announcement.setViewCount(announcement.getViewCount() + 1);
        announcementMapper.updateById(announcement);

        // 标记已读（如果用户已登录）
        if (userId != null) {
            LambdaQueryWrapper<AnnouncementRead> readWrapper = new LambdaQueryWrapper<>();
            readWrapper.eq(AnnouncementRead::getUserId, userId)
                       .eq(AnnouncementRead::getAnnouncementId, id);
            if (announcementReadMapper.selectCount(readWrapper) == 0) {
                AnnouncementRead readRecord = new AnnouncementRead();
                readRecord.setUserId(userId);
                readRecord.setAnnouncementId(id);
                readRecord.setReadTime(LocalDateTime.now());
                announcementReadMapper.insert(readRecord);
            }
        }

        // 返回公告详情
        Map<String, Object> data = new HashMap<>();
        data.put("id", announcement.getId());
        data.put("title", announcement.getTitle());
        data.put("content", announcement.getContent());
        data.put("coverImage", announcement.getCoverImage());
        data.put("category", announcement.getCategory());
        data.put("isTop", announcement.getIsTop());
        data.put("viewCount", announcement.getViewCount());
        data.put("publishTime", announcement.getPublishTime());
        data.put("createTime", announcement.getCreateTime());

        return Result.success(data);
    }

    @Operation(summary = "获取未读公告数量（小程序）")
    @GetMapping("/unread-count")
    public Result<Integer> getUnreadCount() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.success(0);
        }
        Integer count = announcementReadMapper.countUnread(userId);
        return Result.success(count != null ? count : 0);
    }

    // ==================== 管理端API ====================

    @Operation(summary = "公告详情（管理端）")
    @GetMapping("/{id}")
    public Result<Announcement> getAnnouncementById(@PathVariable Long id) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            return Result.error("公告不存在");
        }
        return Result.success(announcement);
    }

    @Operation(summary = "公告列表（管理端）")
    @GetMapping("/admin/list")
    public Result<Map<String, Object>> getAdminAnnouncementList(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        Page<Announcement> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getDeleted, 0);

        if (category != null && !category.isEmpty()) {
            wrapper.eq(Announcement::getCategory, category);
        }
        if (status != null) {
            wrapper.eq(Announcement::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Announcement::getTitle, keyword);
        }

        wrapper.orderByDesc(Announcement::getCreateTime);

        Page<Announcement> result = announcementMapper.selectPage(pageParam, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());

        return Result.success(data);
    }

    @Operation(summary = "创建公告")
    @PostMapping
    public Result<Announcement> createAnnouncement(@RequestBody Announcement announcement) {
        announcement.setViewCount(0);
        announcement.setCreateTime(LocalDateTime.now());
        announcement.setUpdateTime(LocalDateTime.now());
        announcement.setDeleted(0);

        if (announcement.getPublishTime() == null) {
            announcement.setPublishTime(LocalDateTime.now());
        }

        announcementMapper.insert(announcement);
        return Result.success(announcement);
    }

    @Operation(summary = "更新公告")
    @PutMapping("/{id}")
    public Result<String> updateAnnouncement(@PathVariable Long id, @RequestBody Announcement announcement) {
        Announcement existing = announcementMapper.selectById(id);
        if (existing == null) {
            return Result.error("公告不存在");
        }

        announcement.setId(id);
        announcement.setUpdateTime(LocalDateTime.now());
        announcementMapper.updateById(announcement);

        return Result.success("更新成功");
    }

    @Operation(summary = "删除公告")
    @DeleteMapping("/{id}")
    public Result<String> deleteAnnouncement(@PathVariable Long id) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            return Result.error("公告不存在");
        }

        // 使用 deleteById 让 MyBatis-Plus 自动处理 @TableLogic 逻辑删除
        announcementMapper.deleteById(id);

        return Result.success("删除成功");
    }

    @Operation(summary = "切换公告状态")
    @PutMapping("/{id}/status")
    public Result<String> toggleStatus(@PathVariable Long id) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            return Result.error("公告不存在");
        }

        announcement.setStatus(announcement.getStatus() == 1 ? 0 : 1);
        announcement.setUpdateTime(LocalDateTime.now());
        announcementMapper.updateById(announcement);

        return Result.success(announcement.getStatus() == 1 ? "已上架" : "已下架");
    }

    @Operation(summary = "切换置顶状态")
    @PutMapping("/{id}/top")
    public Result<String> toggleTop(@PathVariable Long id) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            return Result.error("公告不存在");
        }

        announcement.setIsTop(announcement.getIsTop() == 1 ? 0 : 1);
        announcement.setUpdateTime(LocalDateTime.now());
        announcementMapper.updateById(announcement);

        return Result.success(announcement.getIsTop() == 1 ? "已置顶" : "已取消置顶");
    }

    @Operation(summary = "获取公告统计数据（管理端）")
    @GetMapping("/admin/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 总数
        LambdaQueryWrapper<Announcement> totalWrapper = new LambdaQueryWrapper<>();
        totalWrapper.eq(Announcement::getDeleted, 0);
        Long total = announcementMapper.selectCount(totalWrapper);
        
        // 已上架
        LambdaQueryWrapper<Announcement> onlineWrapper = new LambdaQueryWrapper<>();
        onlineWrapper.eq(Announcement::getDeleted, 0).eq(Announcement::getStatus, 1);
        Long online = announcementMapper.selectCount(onlineWrapper);
        
        // 已下架
        LambdaQueryWrapper<Announcement> offlineWrapper = new LambdaQueryWrapper<>();
        offlineWrapper.eq(Announcement::getDeleted, 0).eq(Announcement::getStatus, 0);
        Long offline = announcementMapper.selectCount(offlineWrapper);
        
        // 总浏览量
        LambdaQueryWrapper<Announcement> viewWrapper = new LambdaQueryWrapper<>();
        viewWrapper.eq(Announcement::getDeleted, 0);
        List<Announcement> allAnnouncements = announcementMapper.selectList(viewWrapper);
        Long totalViews = allAnnouncements.stream()
            .mapToLong(a -> a.getViewCount() != null ? a.getViewCount() : 0)
            .sum();
        
        stats.put("total", total);
        stats.put("online", online);
        stats.put("offline", offline);
        stats.put("views", totalViews);
        
        return Result.success(stats);
    }

    @Operation(summary = "获取公告阅读统计（管理端）")
    @GetMapping("/admin/{id}/read-stats")
    public Result<Map<String, Object>> getReadStats(@PathVariable Long id) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            return Result.error("公告不存在");
        }

        // 统计已读人数
        Integer readerCount = announcementReadMapper.countReaders(id);

        Map<String, Object> stats = new HashMap<>();
        stats.put("viewCount", announcement.getViewCount()); // 阅读量（含重复）
        stats.put("readerCount", readerCount != null ? readerCount : 0); // 已读人数（去重）

        return Result.success(stats);
    }

    @Operation(summary = "获取已读用户列表（管理端）")
    @GetMapping("/admin/{id}/readers")
    public Result<List<Map<String, Object>>> getReaders(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {

        // 查询已读记录
        Page<AnnouncementRead> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<AnnouncementRead> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnnouncementRead::getAnnouncementId, id)
               .orderByDesc(AnnouncementRead::getReadTime);

        Page<AnnouncementRead> readPage = announcementReadMapper.selectPage(pageParam, wrapper);

        // 获取用户信息
        List<Map<String, Object>> readers = new java.util.ArrayList<>();
        for (AnnouncementRead read : readPage.getRecords()) {
            MemberUser user = memberUserMapper.selectById(read.getUserId());
            Map<String, Object> item = new HashMap<>();
            item.put("userId", read.getUserId());
            item.put("nickname", user != null ? user.getNickname() : "未知用户");
            item.put("avatar", user != null ? user.getAvatarUrl() : null);
            item.put("readTime", read.getReadTime());
            readers.add(item);
        }

        return Result.success(readers);
    }

    // ==================== 辅助方法 ====================

    /**
     * 从请求中解析Token获取用户ID（用于公开接口的可选认证）
     * @param request HTTP请求
     * @return 用户ID，如果未登录则返回null
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            try {
                if (jwtUtil.validateToken(token)) {
                    return jwtUtil.getUserIdFromToken(token);
                }
            } catch (Exception e) {
                log.debug("解析Token失败: {}", e.getMessage());
            }
        }
        return null;
    }
}
