package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.entity.MemberService;
import com.mallmember.service.MemberServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 会员服务Controller
 */
@RestController
@RequestMapping("/api/member-service")
@CrossOrigin
public class MemberServiceController {
    
    @Autowired
    private MemberServiceService memberServiceService;
    
    /**
     * 分页查询
     */
    @GetMapping("/list")
    public Result<Page<MemberService>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status) {
        Page<MemberService> page = memberServiceService.getPage(current, size, category, status);
        return Result.success(page);
    }
    
    /**
     * 按分类获取服务（小程序用）
     */
    @GetMapping("/by-category")
    public Result<Map<String, List<MemberService>>> getByCategory() {
        Map<String, List<MemberService>> result = memberServiceService.getServicesByCategory();
        return Result.success(result);
    }
    
    /**
     * 获取启用的服务列表（小程序用）
     */
    @GetMapping("/active")
    public Result<List<MemberService>> getActive(@RequestParam(required = false) String category) {
        List<MemberService> services = memberServiceService.getActiveServices(category);
        return Result.success(services);
    }
    
    /**
     * 获取详情
     */
    @GetMapping("/{id}")
    public Result<MemberService> getById(@PathVariable Long id) {
        MemberService service = memberServiceService.getById(id);
        if (service == null) {
            return Result.error("服务不存在");
        }
        return Result.success(service);
    }
    
    /**
     * 新增
     */
    @PostMapping
    public Result<String> create(@RequestBody MemberService memberService) {
        boolean success = memberServiceService.save(memberService);
        return success ? Result.success("创建成功") : Result.error("创建失败");
    }
    
    /**
     * 更新
     */
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody MemberService memberService) {
        memberService.setId(id);
        boolean success = memberServiceService.updateById(memberService);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }
    
    /**
     * 删除
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = memberServiceService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }
    
    /**
     * 更新状态
     */
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = memberServiceService.updateStatus(id, status);
        return success ? Result.success("状态更新成功") : Result.error("状态更新失败");
    }
    
    /**
     * 记录使用
     */
    @PutMapping("/{id}/use")
    public Result<String> recordUsage(@PathVariable Long id) {
        try {
            // 先检查服务是否存在
            MemberService service = memberServiceService.getById(id);
            if (service == null) {
                return Result.error("服务不存在");
            }
            
            boolean success = memberServiceService.incrementUsageCount(id);
            return success ? Result.success("使用记录成功") : Result.error("使用记录失败");
        } catch (Exception e) {
            return Result.error("系统异常：" + e.getMessage());
        }
    }
    
    /**
     * 批量更新排序
     */
    @PostMapping("/sort")
    public Result<String> updateSort(@RequestBody List<Map<String, Object>> sortData) {
        boolean success = memberServiceService.updateSortOrder(sortData);
        return success ? Result.success("排序更新成功") : Result.error("排序更新失败");
    }
}
