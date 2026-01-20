package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.entity.Product;
import com.mallmember.mapper.ProductMapper;
import com.mallmember.mapper.ShopMapper;
import com.mallmember.entity.Shop;
import com.mallmember.service.ProductService;
import com.mallmember.service.GoodPriceService;
import com.mallmember.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 商品管理控制器
 */
@Tag(name = "商品管理", description = "商品相关接口")
@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Autowired
    private ProductService productService;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private GoodPriceService goodPriceService;
    
    @Autowired
    private ShopMapper shopMapper;

    @Operation(summary = "分页查询商品列表（带关联信息）")
    @GetMapping("/list")
    public Result<Page<ProductVO>> getPageList(
            @Parameter(description = "当前页", example = "1") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "页大小", example = "10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "商品名称") @RequestParam(required = false) String productName,
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "品牌ID") @RequestParam(required = false) Long brandId,
            @Parameter(description = "店铺ID") @RequestParam(required = false) Long shopId,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "审核状态") @RequestParam(required = false) Integer auditStatus) {
        
        Page<ProductVO> page = productService.getPageListWithVO(current, size, productName, categoryId, brandId, shopId, status, auditStatus);
        return Result.success(page);
    }

    @Operation(summary = "获取推荐商品列表")
    @GetMapping("/recommend")
    public Result<Page<Product>> getRecommendProducts(
            @Parameter(description = "当前页", example = "1") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "页大小", example = "10") @RequestParam(defaultValue = "10") int size) {
        
        Page<Product> page = productService.getRecommendProducts(current, size);
        return Result.success(page);
    }

    @Operation(summary = "获取商品详情")
    @GetMapping(value = "/{id:\\d+}")  // 限制id只能是数字
    public Result<ProductVO> getById(@Parameter(description = "商品ID") @PathVariable Long id) {
        // 使用联表查询获取完整的商品详情（包含店铺、分类、品牌信息）
        ProductVO productVO = productMapper.selectProductVOById(id);
        
        // 填充活动价信息
        if (productVO != null) {
            productService.fillSingleProductActivityPrice(productVO);
        }
        
        return Result.success(productVO);
    }

    @Operation(summary = "新增商品")
    @PostMapping
    public Result<Boolean> save(@RequestBody Product product) {
        boolean result = productService.save(product);
        return Result.success(result);
    }

    @Operation(summary = "更新商品信息")
    @PutMapping
    public Result<Boolean> update(@RequestBody Product product) {
        boolean result = productService.updateById(product);
        
        // 同步更新喵街好价中的商品信息
        if (result && product.getId() != null) {
            goodPriceService.syncProductInfo(product.getId());
        }
        
        return Result.success(result);
    }

    @Operation(summary = "删除商品")
    @DeleteMapping(value = "/{id:\\d+}")
    public Result<Boolean> delete(@Parameter(description = "商品ID") @PathVariable Long id) {
        boolean result = productService.removeById(id);
        return Result.success(result);
    }
    
    @Operation(summary = "批量删除商品")
    @DeleteMapping("/batch")
    public Result<Boolean> batchDelete(@RequestBody java.util.Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        java.util.List<Long> ids = (java.util.List<Long>) params.get("ids");
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的商品");
        }
        boolean result = productService.removeByIds(ids);
        return Result.success(result);
    }

    @Operation(summary = "更新商品库存")
    @PostMapping(value = "/{id:\\d+}/stock")
    public Result<Boolean> updateStock(
            @Parameter(description = "商品ID") @PathVariable Long id,
            @Parameter(description = "库存变化量") @RequestParam Integer quantity) {
        boolean result = productService.updateStock(id, quantity);
        return Result.success(result);
    }

    @Operation(summary = "商品上架")
    @PostMapping(value = "/{id:\\d+}/online")
    public Result<Boolean> onlineProduct(@Parameter(description = "商品ID") @PathVariable Long id) {
        // 1. 获取商品信息
        Product existingProduct = productService.getById(id);
        if (existingProduct == null) {
            return Result.error("商品不存在");
        }
        
        // 2. 检查店铺状态（如果商品有关联店铺）
        if (existingProduct.getShopId() != null) {
            Shop shop = shopMapper.selectById(existingProduct.getShopId());
            if (shop == null || shop.getDeleted() == 1) {
                return Result.error("该商品所属店铺已被删除，无法上架");
            }
            if (shop.getStatus() == 0) {
                return Result.error("该商品所属店铺已被禁用（停业），无法上架");
            }
        }
        
        // 3. 执行上架
        Product product = new Product();
        product.setId(id);
        product.setStatus(1);
        boolean result = productService.updateById(product);
        return Result.success(result);
    }

    @Operation(summary = "商品下架")
    @PostMapping(value = "/{id:\\d+}/offline")
    public Result<Boolean> offlineProduct(@Parameter(description = "商品ID") @PathVariable Long id) {
        Product product = new Product();
        product.setId(id);
        product.setStatus(0);
        boolean result = productService.updateById(product);
        return Result.success(result);
    }

    /**
     * 审核商品（管理员）
     */
    @Operation(summary = "审核商品")
    @PostMapping(value = "/{id}/audit")
    public Result<Boolean> auditProduct(
            @Parameter(description = "商品ID") @PathVariable Long id,
            @RequestBody java.util.Map<String, Object> params) {
        
        Integer auditStatus = Integer.parseInt(params.get("auditStatus").toString());
        String auditRemark = params.get("auditRemark") != null ? params.get("auditRemark").toString() : "";
        
        Product product = new Product();
        product.setId(id);
        product.setAuditStatus(auditStatus);
        product.setAuditRemark(auditRemark);
        product.setAuditTime(java.time.LocalDateTime.now());
        
        // TODO: 设置审核人ID
        // product.setAuditorId(auditorId);
        
        // 业务逻辑优化：
        // 1. 审核通过(1)：自动上架（避免商户二次操作）
        // 2. 审核拒绝(2)：强制下架
        // 3. 撤销审核/重置为待审核(0)：强制下架
        if (auditStatus == 1) {
            product.setStatus(1);  // 审核通过自动上架
        } else if (auditStatus == 0 || auditStatus == 2) {
            product.setStatus(0);  // 自动下架
        }
        
        boolean result = productService.updateById(product);
        
        // 同步更新喵街好价中的商品审核状态和上架状态
        if (result) {
            goodPriceService.syncProductInfo(id);
        }
        
        return Result.success(result);
    }

    /**
     * 获取待审核商品列表（管理员）
     */
    @Operation(summary = "获取待审核商品列表")
    @GetMapping("/audit/pending")
    public Result<Page<ProductVO>> getPendingAuditProducts(
            @Parameter(description = "当前页", example = "1") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "页大小", example = "10") @RequestParam(defaultValue = "10") int size) {
        
        // 查询审核状态为0（待审核）的商品
        Page<ProductVO> page = productService.getPageListWithVO(current, size, null, null, null, null, null, 0);
        return Result.success(page);
    }
    
    /**
     * 获取所有审核商品列表（管理员）
     */
    @Operation(summary = "获取所有审核商品列表")
    @GetMapping("/audit/list")
    public Result<Page<ProductVO>> getAuditProducts(
            @Parameter(description = "当前页", example = "1") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "页大小", example = "10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "审核状态：0-待审核，1-已通过，2-已拒绝") @RequestParam(required = false) Integer auditStatus) {
        
        Page<ProductVO> page = productService.getPageListWithVO(current, size, null, null, null, null, null, auditStatus);
        return Result.success(page);
    }
    
    /**
     * 获取商品统计数据
     */
    @Operation(summary = "获取商品统计数据")
    @GetMapping("/statistics")
    public Result<java.util.Map<String, Object>> getStatistics() {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        
        // 已上架商品数（审核通过且已上架）
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Product> onShelfWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        onShelfWrapper.eq(Product::getStatus, 1).eq(Product::getAuditStatus, 1);
        long onShelfCount = productService.count(onShelfWrapper);
        
        // 已下架商品数（审核通过但已下架）
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Product> offShelfWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        offShelfWrapper.eq(Product::getStatus, 0).eq(Product::getAuditStatus, 1);
        long offShelfCount = productService.count(offShelfWrapper);
        
        // 待审核商品数
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Product> pendingWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        pendingWrapper.eq(Product::getAuditStatus, 0);
        long pendingCount = productService.count(pendingWrapper);
        
        // 商品总数
        long totalCount = productService.count();
        
        stats.put("onShelfCount", onShelfCount);
        stats.put("offShelfCount", offShelfCount);
        stats.put("pendingCount", pendingCount);
        stats.put("totalCount", totalCount);
        
        return Result.success(stats);
    }
}
