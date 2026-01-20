package com.mallmember.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mallmember.common.Result;
import com.mallmember.entity.JobRecruitment;
import com.mallmember.entity.Shop;
import com.mallmember.mapper.ShopMapper;
import com.mallmember.service.JobRecruitmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 招聘信息控制器（用户端公开接口）
 */
@Tag(name = "招聘信息", description = "用户端招聘信息接口")
@RestController
@RequestMapping("/api/recruitment")
@RequiredArgsConstructor
public class JobRecruitmentController {
    
    private final JobRecruitmentService recruitmentService;
    private final ShopMapper shopMapper;
    
    @Operation(summary = "招聘列表（公开）")
    @GetMapping
    public Result<IPage<JobRecruitment>> list(
            @RequestParam(required = false) Long shopId,
            @RequestParam(required = false) String jobType,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        IPage<JobRecruitment> result = recruitmentService.getPublicPage(shopId, jobType, keyword, page, size);
        return Result.success(result);
    }
    
    @Operation(summary = "招聘详情")
    @GetMapping("/{id}")
    public Result<JobRecruitment> detail(@PathVariable Long id) {
        JobRecruitment recruitment = recruitmentService.getById(id);
        if (recruitment == null || recruitment.getStatus() != JobRecruitment.STATUS_APPROVED) {
            return Result.error("招聘信息不存在");
        }
        
        // ✅ 补充店铺logo
        if (recruitment.getShopId() != null) {
            Shop shop = shopMapper.selectById(recruitment.getShopId());
            if (shop != null) {
                recruitment.setShopLogo(shop.getShopLogo());
            }
        }
        
        // 增加浏览次数
        recruitmentService.incrementViewCount(id);
        
        return Result.success(recruitment);
    }
}
