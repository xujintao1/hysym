package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.context.UserContext;
import com.mallmember.entity.Feedback;
import com.mallmember.entity.MemberUser;
import com.mallmember.mapper.FeedbackMapper;
import com.mallmember.service.MemberUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 意见反馈控制器
 */
@Slf4j
@Tag(name = "意见反馈", description = "意见反馈相关API")
@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackMapper feedbackMapper;
    private final MemberUserService memberUserService;

    // ==================== 小程序端API ====================

    @Operation(summary = "提交反馈（小程序）")
    @PostMapping("/submit")
    public Result<Feedback> submitFeedback(@RequestBody Feedback feedback) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        // 获取用户信息
        MemberUser user = memberUserService.getById(userId);
        feedback.setUserId(userId);
        feedback.setUserNickname(user != null ? user.getNickname() : "匿名用户");
        feedback.setUserPhone(user != null ? user.getPhone() : null);
        feedback.setStatus(0); // 待处理
        feedback.setCreateTime(LocalDateTime.now());
        feedback.setUpdateTime(LocalDateTime.now());
        feedback.setDeleted(0);

        feedbackMapper.insert(feedback);
        log.info("用户提交反馈: userId={}, feedbackId={}", userId, feedback.getId());

        return Result.success(feedback);
    }

    @Operation(summary = "我的反馈列表（小程序）")
    @GetMapping("/my")
    public Result<Map<String, Object>> getMyFeedbacks(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        Page<Feedback> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Feedback::getUserId, userId)
               .eq(Feedback::getDeleted, 0)
               .orderByDesc(Feedback::getCreateTime);

        Page<Feedback> result = feedbackMapper.selectPage(pageParam, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());

        return Result.success(data);
    }

    @Operation(summary = "反馈详情（小程序）")
    @GetMapping("/detail/{id}")
    public Result<Feedback> getFeedbackDetail(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null || !feedback.getUserId().equals(userId)) {
            return Result.error("反馈不存在");
        }

        return Result.success(feedback);
    }

    // ==================== 管理端API ====================

    @Operation(summary = "反馈列表（管理端）")
    @GetMapping("/list")
    public Result<Map<String, Object>> getFeedbackList(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer feedbackType,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        Page<Feedback> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Feedback::getDeleted, 0);

        if (status != null) {
            wrapper.eq(Feedback::getStatus, status);
        }
        if (feedbackType != null) {
            wrapper.eq(Feedback::getFeedbackType, feedbackType);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Feedback::getContent, keyword)
                    .or().like(Feedback::getUserNickname, keyword)
                    .or().like(Feedback::getUserPhone, keyword));
        }
        wrapper.orderByDesc(Feedback::getCreateTime);

        Page<Feedback> result = feedbackMapper.selectPage(pageParam, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());

        return Result.success(data);
    }

    @Operation(summary = "反馈详情（管理端）")
    @GetMapping("/admin/{id}")
    public Result<Feedback> getAdminFeedbackDetail(@PathVariable Long id) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            return Result.error("反馈不存在");
        }
        return Result.success(feedback);
    }

    @Operation(summary = "反馈统计（管理端）")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // 总数
        LambdaQueryWrapper<Feedback> totalWrapper = new LambdaQueryWrapper<>();
        totalWrapper.eq(Feedback::getDeleted, 0);
        stats.put("total", feedbackMapper.selectCount(totalWrapper));

        // 待处理
        LambdaQueryWrapper<Feedback> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(Feedback::getDeleted, 0).eq(Feedback::getStatus, 0);
        stats.put("pending", feedbackMapper.selectCount(pendingWrapper));

        // 处理中
        LambdaQueryWrapper<Feedback> processingWrapper = new LambdaQueryWrapper<>();
        processingWrapper.eq(Feedback::getDeleted, 0).eq(Feedback::getStatus, 1);
        stats.put("processing", feedbackMapper.selectCount(processingWrapper));

        // 已回复
        LambdaQueryWrapper<Feedback> repliedWrapper = new LambdaQueryWrapper<>();
        repliedWrapper.eq(Feedback::getDeleted, 0).eq(Feedback::getStatus, 2);
        stats.put("replied", feedbackMapper.selectCount(repliedWrapper));

        return Result.success(stats);
    }

    @Operation(summary = "回复反馈（管理端）")
    @PostMapping("/reply/{id}")
    public Result<String> replyFeedback(
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        
        String replyContent = params.get("replyContent");
        if (replyContent == null || replyContent.trim().isEmpty()) {
            return Result.error("回复内容不能为空");
        }

        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            return Result.error("反馈不存在");
        }

        feedback.setReplyContent(replyContent.trim());
        feedback.setReplyTime(LocalDateTime.now());
        feedback.setReplyAdminId(UserContext.getUserId());
        feedback.setStatus(2); // 已回复
        feedback.setUpdateTime(LocalDateTime.now());

        feedbackMapper.updateById(feedback);
        log.info("管理员回复反馈: feedbackId={}", id);

        return Result.success("回复成功");
    }

    @Operation(summary = "更新反馈状态（管理端）")
    @PutMapping("/status/{id}")
    public Result<String> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> params) {
        
        Integer status = params.get("status");
        if (status == null) {
            return Result.error("状态不能为空");
        }

        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            return Result.error("反馈不存在");
        }

        feedback.setStatus(status);
        feedback.setUpdateTime(LocalDateTime.now());
        feedbackMapper.updateById(feedback);

        return Result.success("状态更新成功");
    }

    @Operation(summary = "删除反馈（管理端）")
    @DeleteMapping("/{id}")
    public Result<String> deleteFeedback(@PathVariable Long id) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            return Result.error("反馈不存在");
        }

        // 使用 deleteById 让 MyBatis-Plus 自动处理 @TableLogic 逻辑删除
        feedbackMapper.deleteById(id);

        return Result.success("删除成功");
    }
}
