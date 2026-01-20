package com.mallmember.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mallmember.common.Result;
import com.mallmember.entity.RentalInfo;
import com.mallmember.service.RentalInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 招租信息控制器（用户端公开接口）
 */
@Tag(name = "招租信息", description = "用户端招租信息接口")
@RestController
@RequestMapping("/api/rental")
@RequiredArgsConstructor
public class RentalInfoController {
    
    private final RentalInfoService rentalInfoService;
    
    @Operation(summary = "招租列表（公开）")
    @GetMapping
    public Result<IPage<RentalInfo>> list(
            @RequestParam(required = false) String rentalType,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        IPage<RentalInfo> result = rentalInfoService.getPublicPage(rentalType, keyword, page, size);
        return Result.success(result);
    }
    
    @Operation(summary = "招租详情")
    @GetMapping("/{id}")
    public Result<RentalInfo> detail(@PathVariable Long id) {
        RentalInfo rental = rentalInfoService.getById(id);
        if (rental == null || rental.getStatus() != RentalInfo.STATUS_ONLINE) {
            return Result.error("招租信息不存在");
        }
        
        // 增加浏览次数
        rentalInfoService.incrementViewCount(id);
        
        return Result.success(rental);
    }
}
