package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.entity.PointsExchangeRecord;
import com.mallmember.entity.PointsProduct;
import com.mallmember.service.PointsMallService;
import com.mallmember.service.PointsService;
import com.mallmember.context.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 积分商城控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/points-mall")
@RequiredArgsConstructor
@Tag(name = "积分商城", description = "积分商城相关接口")
public class PointsMallController {

    private final PointsMallService pointsMallService;
    private final PointsService pointsService;

    // ==================== 小程序端接口 ====================

    @GetMapping("/products")
    @Operation(summary = "获取积分商品列表（小程序）")
    public Result<List<PointsProduct>> getAvailableProducts(
            @RequestParam(required = false) String category) {
        List<PointsProduct> products = pointsMallService.getAvailableProducts(category);
        return Result.success(products);
    }

    @GetMapping("/products/{id}")
    @Operation(summary = "获取商品详情")
    public Result<PointsProduct> getProductDetail(@PathVariable Long id) {
        PointsProduct product = pointsMallService.getProductById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }
        return Result.success(product);
    }

    @PostMapping("/exchange")
    @Operation(summary = "兑换商品")
    public Result<PointsExchangeRecord> exchangeProduct(@RequestBody Map<String, Object> params) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        Long productId = Long.valueOf(params.get("productId").toString());
        Integer quantity = params.get("quantity") != null ? 
                Integer.valueOf(params.get("quantity").toString()) : 1;
        String receiverName = params.get("receiverName") != null ? 
                params.get("receiverName").toString() : null;
        String receiverPhone = params.get("receiverPhone") != null ? 
                params.get("receiverPhone").toString() : null;
        String receiverAddress = params.get("receiverAddress") != null ? 
                params.get("receiverAddress").toString() : null;
        
        try {
            PointsExchangeRecord record = pointsMallService.exchangeProduct(
                    userId, productId, quantity, receiverName, receiverPhone, receiverAddress);
            return Result.success(record);
        } catch (Exception e) {
            log.error("积分兑换失败: userId={}, productId={}, error={}", userId, productId, e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/my-exchanges")
    @Operation(summary = "获取我的兑换记录")
    public Result<Page<PointsExchangeRecord>> getMyExchangeRecords(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {  // 支持多状态如"3,4"
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        Page<PointsExchangeRecord> records = pointsMallService.getUserExchangeRecords(userId, page, size, status);
        return Result.success(records);
    }

    @PostMapping("/exchanges/{id}/confirm")
    @Operation(summary = "确认收货")
    public Result<String> confirmReceive(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        try {
            pointsMallService.confirmReceive(id, userId);
            return Result.success("确认收货成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // ==================== 后台管理接口 ====================

    @GetMapping("/admin/stats")
    @Operation(summary = "获取积分商城统计数据")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = pointsMallService.getStats();
        return Result.success(stats);
    }

    @GetMapping("/admin/products")
    @Operation(summary = "获取商品列表（后台）")
    public Result<Page<PointsProduct>> getProductPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        Page<PointsProduct> products = pointsMallService.getProductPage(page, size, category, status, keyword);
        return Result.success(products);
    }

    @PostMapping("/admin/products")
    @Operation(summary = "创建商品")
    public Result<PointsProduct> createProduct(@RequestBody PointsProduct product) {
        try {
            PointsProduct created = pointsMallService.createProduct(product);
            return Result.success(created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/admin/products/{id}")
    @Operation(summary = "更新商品")
    public Result<String> updateProduct(@PathVariable Long id, @RequestBody PointsProduct product) {
        try {
            product.setId(id);
            pointsMallService.updateProduct(product);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/admin/products/{id}")
    @Operation(summary = "删除商品")
    public Result<String> deleteProduct(@PathVariable Long id) {
        try {
            pointsMallService.deleteProduct(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/admin/products/{id}/status")
    @Operation(summary = "上架/下架商品")
    public Result<String> updateProductStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            pointsMallService.updateProductStatus(id, status);
            return Result.success(status == 1 ? "上架成功" : "下架成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/admin/exchanges")
    @Operation(summary = "获取兑换记录列表（后台）")
    public Result<Page<PointsExchangeRecord>> getAllExchangeRecords(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        Page<PointsExchangeRecord> records = pointsMallService.getAllExchangeRecords(page, size, status, keyword);
        return Result.success(records);
    }

    @PostMapping("/admin/exchanges/{id}/ship")
    @Operation(summary = "发货")
    public Result<String> shipExchange(
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        try {
            String logisticsCompany = params.get("logisticsCompany");
            String logisticsNo = params.get("logisticsNo");
            pointsMallService.shipExchange(id, logisticsCompany, logisticsNo);
            return Result.success("发货成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/admin/exchanges/{id}/cancel")
    @Operation(summary = "取消兑换")
    public Result<String> cancelExchange(
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        try {
            String reason = params.get("reason");
            pointsMallService.cancelExchange(id, reason);
            return Result.success("取消成功，积分已退还");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/my-exchanges/{id}/refund")
    @Operation(summary = "用户申请退款")
    public Result<String> refundExchange(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        try {
            pointsMallService.userRefundExchange(id, userId);
            return Result.success("退款成功，积分已退还");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    // ==================== 核销服务台接口 ====================
    
    @GetMapping("/verify/pending-count")
    @Operation(summary = "获取待核销兑换数量")
    public Result<Map<String, Object>> getPendingExchangeCount() {
        int count = pointsMallService.getPendingExchangeCount();
        return Result.success(Map.of("count", count));
    }
    
    @GetMapping("/verify/query")
    @Operation(summary = "根据兑换码查询信息")
    public Result<PointsExchangeRecord> queryByExchangeCode(@RequestParam String code) {
        PointsExchangeRecord record = pointsMallService.getByExchangeCode(code);
        if (record == null) {
            return Result.error("兑换码不存在");
        }
        return Result.success(record);
    }
    
    @PostMapping("/verify/confirm")
    @Operation(summary = "核销兑换码")
    public Result<PointsExchangeRecord> verifyExchangeCode(@RequestBody Map<String, String> params) {
        String code = params.get("code");
        if (code == null || code.isEmpty()) {
            return Result.error("兑换码不能为空");
        }
        try {
            Long operatorId = UserContext.getUserId();
            PointsExchangeRecord record = pointsMallService.verifyExchangeCode(code, operatorId);
            return Result.success(record);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/verify/stats")
    @Operation(summary = "获取核销统计数据（今日核销、累计核销）")
    public Result<Map<String, Object>> getVerifyStats() {
        try {
            Map<String, Object> stats = pointsMallService.getVerifyStats();
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/verify/today-records")
    @Operation(summary = "获取今日核销记录")
    public Result<List<PointsExchangeRecord>> getTodayVerifyRecords() {
        try {
            List<PointsExchangeRecord> records = pointsMallService.getTodayVerifyRecords();
            return Result.success(records);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
