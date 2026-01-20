package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.context.UserContext;
import com.mallmember.dto.CashierDTO;
import com.mallmember.entity.Order;
import com.mallmember.entity.Product;
import com.mallmember.entity.Refund;
import com.mallmember.entity.Shop;
import com.mallmember.entity.Category;
import com.mallmember.entity.Brand;
import com.mallmember.service.MerchantService;
import com.mallmember.service.MerchantSettlementService;
import com.mallmember.service.ProductService;
import com.mallmember.service.RefundManagementService;
import com.mallmember.service.ICategoryService;
import com.mallmember.service.IBrandService;
import com.mallmember.service.ShopAuditService;
import com.mallmember.service.IOrderManagementService;
import com.mallmember.dto.ShopUpdateDTO;
import com.mallmember.vo.ShopInfoVO;
import com.mallmember.vo.MerchantCouponPageVO;
import com.mallmember.vo.MerchantGoodPricePageVO;
import com.mallmember.vo.ProductVO;
import com.mallmember.vo.MerchantStatsVO;
import com.mallmember.vo.OrderVO;
import com.mallmember.entity.GoodPrice;
import com.mallmember.service.GoodPriceService;
import com.mallmember.entity.Coupon;
import com.mallmember.entity.ShopApply;
import com.mallmember.service.ICouponService;
import com.mallmember.service.JobRecruitmentService;
import com.mallmember.mapper.ShopApplyMapper;
import com.mallmember.mapper.MemberUserMapper;
import com.mallmember.entity.MemberUser;
import com.mallmember.entity.JobRecruitment;
import com.mallmember.dto.ShopApplyDTO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商户端控制器
 */
@Slf4j
@Tag(name = "商户管理", description = "商户端相关接口")
@RestController
@RequestMapping("/api/merchant")
@RequiredArgsConstructor
public class MerchantController {
    
    private final MerchantService merchantService;
    private final ProductService productService;
    private final RefundManagementService refundService;
    private final ICategoryService categoryService;
    private final IBrandService brandService;
    private final ShopAuditService shopAuditService;
    private final ICouponService couponService;
    private final GoodPriceService goodPriceService;
    private final JobRecruitmentService recruitmentService;
    private final IOrderManagementService orderManagementService;
    private final ShopApplyMapper shopApplyMapper;
    private final MemberUserMapper memberUserMapper;
    private final MerchantSettlementService settlementService;
    
    /**
     * 获取商户信息
     */
    @Operation(summary = "获取商户信息")
    @GetMapping("/info")
    public Result<Map<String, Object>> getMerchantInfo() {
        Long userId = UserContext.getUserId();
        
        // 检查是否是商户
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        if (shop == null) {
            return Result.error("店铺信息不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("isMerchant", true);
        result.put("shopInfo", shop);
        
        return Result.success(result);
    }
    
    /**
     * 获取今日数据统计
     */
    @Operation(summary = "获取今日数据统计")
    @GetMapping("/today-stats")
    public Result<Map<String, Object>> getTodayStats() {
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        Map<String, Object> stats = merchantService.getTodayStats(shop.getId());
        
        return Result.success(stats);
    }
    
    /**
     * 核销取货码
     */
    @Operation(summary = "核销取货码")
    @PostMapping("/pickup/verify")
    public Result<Order> verifyPickupCode(
            @Parameter(description = "取货码") @RequestParam String pickupCode) {
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        try {
            Order order = merchantService.verifyPickupCode(pickupCode, shop.getId());
            return Result.success(order);
        } catch (RuntimeException e) {
            log.error("核销失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取商户订单列表
     */
    @Operation(summary = "获取商户订单列表")
    @GetMapping("/orders")
    public Result<Page<Order>> getMerchantOrders(
            @Parameter(description = "订单状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "订单来源：1-线上，2-店内") @RequestParam(required = false) Integer orderSource,
            @Parameter(description = "订单号搜索") @RequestParam(required = false) String orderNo,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") Integer pageSize) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        Page<Order> orders = merchantService.getMerchantOrders(shop.getId(), status, orderSource, orderNo, page, pageSize);
        
        return Result.success(orders);
    }
    
    /**
     * 店内收银（创建订单并支付）
     */
    @Operation(summary = "店内收银")
    @PostMapping("/cashier/checkout")
    public Result<Order> checkout(@RequestBody CashierDTO dto) {
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        try {
            Order order = merchantService.createInStoreOrder(dto, shop.getId());
            return Result.success(order);
        } catch (RuntimeException e) {
            log.error("店内收银失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 扫描顾客会员卡（获取顾客信息）
     */
    @Operation(summary = "扫描顾客会员卡")
    @PostMapping("/cashier/scan-customer")
    public Result<Map<String, Object>> scanCustomerCard(@RequestBody Map<String, String> params) {
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        try {
            String code = params.get("code");
            if (code == null || code.trim().isEmpty()) {
                return Result.error("请提供会员卡号或二维码");
            }
            
            Map<String, Object> customerInfo = merchantService.scanCustomerCard(code);
            return Result.success(customerInfo);
        } catch (RuntimeException e) {
            log.error("扫描会员卡失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 会员卡收款（扣减顾客会员卡余额）
     */
    @Operation(summary = "会员卡收款")
    @PostMapping("/cashier/card-pay")
    public Result<Map<String, Object>> cardPay(@RequestBody Map<String, Object> params) {
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        try {
            Long customerId = Long.valueOf(params.get("customerId").toString());
            BigDecimal amount = new BigDecimal(params.get("amount").toString());
            String remark = params.get("remark") != null ? params.get("remark").toString() : null;
            
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("金额必须大于0");
            }
            
            Map<String, Object> result = merchantService.cardPay(customerId, amount, shop.getId(), shop.getShopName(), remark);
            return Result.success(result);
        } catch (RuntimeException e) {
            log.error("会员卡收款失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 现金/微信收款（仅记录交易流水）
     */
    @Operation(summary = "现金/微信收款")
    @PostMapping("/cashier/cash-pay")
    public Result<Map<String, Object>> cashPay(@RequestBody Map<String, Object> params) {
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        try {
            BigDecimal amount = new BigDecimal(params.get("amount").toString());
            String paymentMethod = params.get("paymentMethod") != null ? 
                params.get("paymentMethod").toString() : "CASH";
            String remark = params.get("remark") != null ? params.get("remark").toString() : null;
            
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("金额必须大于0");
            }
            
            Map<String, Object> result = merchantService.cashPay(amount, paymentMethod, shop.getId(), shop.getShopName(), remark);
            return Result.success(result);
        } catch (RuntimeException e) {
            log.error("现金收款失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取收银记录
     */
    @Operation(summary = "获取收银记录")
    @GetMapping("/cashier/records")
    public Result<Map<String, Object>> getCashierRecords(
            @Parameter(description = "开始日期") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) String endDate,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") Integer pageSize) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        try {
            Map<String, Object> result = merchantService.getCashierRecords(shop.getId(), startDate, endDate, page, pageSize);
            return Result.success(result);
        } catch (RuntimeException e) {
            log.error("获取收银记录失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    // ==================== 商品管理 ====================
    
    /**
     * 新增商品（提交审核）
     */
    @Operation(summary = "新增商品")
    @PostMapping("/products")
    public Result<Product> createProduct(@RequestBody Product product) {
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        // 生成商品编码：店铺ID + 时间戳
        String productCode = "P" + shop.getId() + System.currentTimeMillis();
        
        // 设置商户ID和初始状态
        product.setShopId(shop.getId());
        product.setProductCode(productCode);
        product.setAuditStatus(0);  // 待审核
        product.setStatus(0);        // 默认下架
        product.setDeleted(0);
        product.setCreateTime(java.time.LocalDateTime.now());
        
        boolean success = productService.save(product);
        
        if (success) {
            log.info("商户新增商品 - shopId: {}, productId: {}, productName: {}, categoryId: {}, brandId: {}", 
                    shop.getId(), product.getId(), product.getProductName(), 
                    product.getCategoryId(), product.getBrandId());
            return Result.success(product);
        } else {
            return Result.error("新增商品失败");
        }
    }
    
    /**
     * 更新商品信息
     */
    @Operation(summary = "更新商品信息")
    @PutMapping("/products/{productId}")
    public Result<String> updateProduct(
            @Parameter(description = "商品ID") @PathVariable Long productId,
            @RequestBody Product product) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        // 验证商品是否属于该商户
        Product existingProduct = productService.getById(productId);
        if (existingProduct == null) {
            return Result.error("商品不存在");
        }
        
        if (!existingProduct.getShopId().equals(shop.getId())) {
            return Result.error("无权操作该商品");
        }
        
        // 判断是否需要重新审核
        boolean needReaudit = false;
        
        // 1. 如果商品原来是待审核状态，允许直接修改，保持待审核状态
        if (existingProduct.getAuditStatus() != null && existingProduct.getAuditStatus() == 0) {
            product.setAuditStatus(0);  // 保持待审核状态
            product.setStatus(0);  // 保持下架状态
            log.info("待审核商品允许修改，保持待审核状态 - productId: {}", productId);
        }
        // 2. 如果商品原来是被拒绝状态，任何修改都需要重新审核
        else if (existingProduct.getAuditStatus() != null && existingProduct.getAuditStatus() == 2) {
            needReaudit = true;
            log.info("商品原为拒绝状态，将重新提交审核 - productId: {}", productId);
        }
        // 3. 如果是已通过的商品，修改了关键信息需要重新审核
        else if (existingProduct.getAuditStatus() != null && existingProduct.getAuditStatus() == 1 &&
            (!product.getProductName().equals(existingProduct.getProductName()) ||
            !java.util.Objects.equals(product.getDescription(), existingProduct.getDescription()) ||
            !java.util.Objects.equals(product.getMainImage(), existingProduct.getMainImage()) ||
            !java.util.Objects.equals(product.getCategoryId(), existingProduct.getCategoryId()) ||
            !java.util.Objects.equals(product.getBrandId(), existingProduct.getBrandId()))) {
            needReaudit = true;
            log.info("已通过商品关键信息已修改，将重新提交审核 - productId: {}", productId);
        }
        
        // 如果需要重新审核，重置审核状态并自动下架
        if (needReaudit) {
            product.setAuditStatus(0);  // 重置为待审核
            product.setStatus(0);  // 自动下架，等待审核通过后再上架
            product.setAuditRemark(null);  // 清空拒绝原因
            product.setAuditTime(null);  // 清空审核时间
            log.info("商品需要重新审核，已自动下架 - productId: {}", productId);
        }
        
        product.setId(productId);
        product.setShopId(shop.getId());
        boolean success = productService.updateById(product);
        
        // 同步更新喵街好价中的商品信息
        if (success) {
            goodPriceService.syncProductInfo(productId);
        }
        
        String message = needReaudit ? "商品已更新并重新提交审核" : "商品更新成功";
        log.info("商户更新商品 - shopId: {}, productId: {}, needReaudit: {}", shop.getId(), productId, needReaudit);
        return success ? Result.success(message) : Result.error("商品更新失败");
    }
    
    /**
     * 删除商品
     */
    @Operation(summary = "删除商品")
    @DeleteMapping("/products/{productId}")
    public Result<String> deleteProduct(@Parameter(description = "商品ID") @PathVariable Long productId) {
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        // 验证商品是否属于该商户
        Product product = productService.getById(productId);
        if (product == null) {
            return Result.error("商品不存在");
        }
        
        if (!product.getShopId().equals(shop.getId())) {
            return Result.error("无权操作该商品");
        }
        
        // 物理删除
        boolean success = productService.removeById(productId);
        
        log.info("商户删除商品 - shopId: {}, productId: {}", shop.getId(), productId);
        return success ? Result.success("商品删除成功") : Result.error("商品删除失败");
    }
    
    /**
     * 获取所有商品分类（用于商户选择）
     */
    @Operation(summary = "获取商品分类列表")
    @GetMapping("/categories")
    public Result<List<Category>> getCategories() {
        // 获取所有启用的分类
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Category> queryWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        queryWrapper.eq("status", 1); // 只获取启用的分类
        queryWrapper.eq("deleted", 0); // 只获取未删除的分类
        queryWrapper.orderByAsc("sort_order");
        
        List<Category> categories = categoryService.list(queryWrapper);
        
        log.info("查询到 {} 个启用的分类", categories.size());
        
        return Result.success(categories);
    }
    
    /**
     * 获取所有商品品牌（用于商户选择）
     */
    @Operation(summary = "获取商品品牌列表")
    @GetMapping("/brands")
    public Result<List<Brand>> getBrands() {
        // 获取所有启用的品牌
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Brand> queryWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        queryWrapper.eq("status", 1); // 只获取启用的品牌
        queryWrapper.eq("deleted", 0); // 只获取未删除的品牌
        queryWrapper.orderByAsc("sort_order");
        
        List<Brand> brands = brandService.list(queryWrapper);
        
        log.info("查询到 {} 个启用的品牌", brands.size());
        
        return Result.success(brands);
    }
    
    /**
     * 获取商户商品列表（返回ProductVO，包含喵街好价状态）
     */
    @Operation(summary = "获取商户商品列表")
    @GetMapping("/products")
    public Result<Page<ProductVO>> getMerchantProducts(
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "状态：0-下架，1-上架") @RequestParam(required = false) Integer status,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") Integer pageSize) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        // 使用ProductService的getPageListWithVO方法，返回包含喵街好价状态的ProductVO
        Page<ProductVO> result = productService.getPageListWithVO(
            page, pageSize, keyword, null, null, shop.getId(), status
        );
        
        return Result.success(result);
    }
    
    /**
     * 更新商品库存
     */
    @Operation(summary = "更新商品库存")
    @PutMapping("/products/{productId}/stock")
    public Result<String> updateProductStock(
            @Parameter(description = "商品ID") @PathVariable Long productId,
            @Parameter(description = "库存数量") @RequestParam Integer stock) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        // 验证商品是否属于该商户
        Product product = productService.getById(productId);
        if (product == null) {
            return Result.error("商品不存在");
        }
        
        if (!product.getShopId().equals(shop.getId())) {
            return Result.error("无权操作该商品");
        }
        
        // 更新库存
        product.setStock(stock);
        boolean success = productService.updateById(product);
        
        // 同步更新喵街好价中的商品信息
        if (success) {
            goodPriceService.syncProductInfo(productId);
        }
        
        return success ? Result.success("库存更新成功") : Result.error("库存更新失败");
    }
    
    /**
     * 更新商品价格
     */
    @Operation(summary = "更新商品价格")
    @PutMapping("/products/{productId}/price")
    public Result<String> updateProductPrice(
            @Parameter(description = "商品ID") @PathVariable Long productId,
            @Parameter(description = "价格") @RequestParam BigDecimal price) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        // 验证商品是否属于该商户
        Product product = productService.getById(productId);
        if (product == null) {
            return Result.error("商品不存在");
        }
        
        if (!product.getShopId().equals(shop.getId())) {
            return Result.error("无权操作该商品");
        }
        
        // 更新价格
        product.setPrice(price);
        boolean success = productService.updateById(product);
        
        // 同步更新喵街好价中的商品信息
        if (success) {
            goodPriceService.syncProductInfo(productId);
        }
        
        return success ? Result.success("价格更新成功") : Result.error("价格更新失败");
    }
    
    /**
     * 商品上下架
     */
    @Operation(summary = "商品上下架")
    @PutMapping("/products/{productId}/status")
    public Result<String> updateProductStatus(
            @Parameter(description = "商品ID") @PathVariable Long productId,
            @Parameter(description = "状态：0-下架，1-上架") @RequestParam Integer status) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        // 验证商品是否属于该商户
        Product product = productService.getById(productId);
        if (product == null) {
            return Result.error("商品不存在");
        }
        
        if (!product.getShopId().equals(shop.getId())) {
            return Result.error("无权操作该商品");
        }
        
        // 上架时需要审核通过
        if (status == 1 && product.getAuditStatus() != 1) {
            return Result.error("商品未通过审核，无法上架");
        }
        
        // 更新状态
        product.setStatus(status);
        boolean success = productService.updateById(product);
        
        // 注意：状态更新不同步到喵街好价，因为喵街好价有独立的上下架控制
        
        String statusText = status == 1 ? "上架" : "下架";
        return success ? Result.success("商品" + statusText + "成功") : Result.error("商品" + statusText + "失败");
    }
    
    // ==================== 售后管理 ====================
    
    /**
     * 获取商户退货列表
     */
    @Operation(summary = "获取商户退货列表")
    @GetMapping("/refunds")
    public Result<Page<Refund>> getMerchantRefunds(
            @Parameter(description = "状态：1-待审核，2-已同意，3-已拒绝，4-已退款") @RequestParam(required = false) Integer status,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") Integer pageSize) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        // 通过orderId关联查询属于该商户的退款
        Page<Refund> refundPage = new Page<>(page, pageSize);
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Refund> queryWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        
        // 子查询：获取该商户的所有订单ID
        queryWrapper.inSql("order_id", "SELECT id FROM `order` WHERE shop_id = " + shop.getId());
        
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderByDesc("create_time");
        
        Page<Refund> result = refundService.page(refundPage, queryWrapper);
        return Result.success(result);
    }
    
    /**
     * 审核退货申请
     */
    @Operation(summary = "审核退货申请")
    @PostMapping("/refunds/{refundId}/audit")
    public Result<String> auditRefund(
            @Parameter(description = "退款ID") @PathVariable Long refundId,
            @RequestBody Map<String, Object> params) {
        
        Boolean approved = (Boolean) params.get("approved");
        String remark = (String) params.get("remark");
        
        if (approved == null) {
            return Result.error("请选择同意或拒绝");
        }
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        // 验证退款是否属于该商户
        Refund refund = refundService.getById(refundId);
        if (refund == null) {
            return Result.error("退款记录不存在");
        }
        
        // 通过orderId直接查询订单，验证是否属于该商户
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Order> orderQuery = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        orderQuery.eq("id", refund.getOrderId());
        orderQuery.eq("shop_id", shop.getId());
        
        // ✅ 修复：直接通过orderId和shopId查询，而不是分页查询
        long orderCount = merchantService.countOrdersByShopAndOrderId(shop.getId(), refund.getOrderId());
        
        if (orderCount == 0) {
            return Result.error("无权操作该退款");
        }
        
        try {
            // 调用RefundService的审核方法
            com.mallmember.dto.AuditRefundDTO dto = new com.mallmember.dto.AuditRefundDTO();
            dto.setStatus(approved ? 2 : 3); // 2-同意，3-拒绝
            dto.setAuditRemark(remark != null ? remark : (approved ? "商户同意退款" : "商户拒绝退款"));
            
            refundService.auditRefund(refundId, dto);
            
            return Result.success(approved ? "已同意退款" : "已拒绝退款");
        } catch (Exception e) {
            log.error("审核退款失败", e);
            return Result.error("审核失败：" + e.getMessage());
        }
    }
    
    /**
     * 处理退款（退款方式由系统自动原路返回）
     */
    @Operation(summary = "处理退款")
    @PostMapping("/refunds/{refundId}/process")
    public Result<String> processRefund(
            @Parameter(description = "退款ID") @PathVariable Long refundId,
            @RequestBody(required = false) Map<String, Object> params) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        // 验证退款是否属于该商户
        Refund refund = refundService.getById(refundId);
        if (refund == null) {
            return Result.error("退款记录不存在");
        }
        
        // 验证订单归属
        Order order = merchantService.getMerchantOrders(shop.getId(), null, null, null, 1, 1)
            .getRecords().stream()
            .filter(o -> o.getId().equals(refund.getOrderId()))
            .findFirst()
            .orElse(null);
        
        if (order == null || !order.getShopId().equals(shop.getId())) {
            return Result.error("无权操作该退款");
        }
        
        try {
            // 调用RefundService的处理方法（退款方式由系统自动判断）
            com.mallmember.dto.ProcessRefundDTO dto = new com.mallmember.dto.ProcessRefundDTO();
            String remark = params != null && params.get("remark") != null ? 
                params.get("remark").toString() : "商户处理退款";
            dto.setRemark(remark);
            
            refundService.processRefund(refundId, dto);
            
            return Result.success("退款处理成功（已自动原路返回）");
        } catch (Exception e) {
            log.error("处理退款失败", e);
            return Result.error("处理失败：" + e.getMessage());
        }
    }
    
    /**
     * 现场退货退款（用于已完成/已核销订单）
     */
    @Operation(summary = "现场退货退款")
    @PostMapping("/refunds/instore-refund")
    public Result<String> createInStoreRefund(@RequestBody Map<String, Object> params) {
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        try {
            String orderNo = (String) params.get("orderNo");
            String reason = (String) params.get("reason");
            
            if (orderNo == null || orderNo.trim().isEmpty()) {
                return Result.error("订单号不能为空");
            }
            
            if (reason == null || reason.trim().isEmpty()) {
                reason = "顾客现场退货";
            }
            
            // 查询订单 - 直接通过订单号和店铺ID精确查询
            Order order = merchantService.getOrderByNoAndShopId(orderNo, shop.getId());
            
            if (order == null) {
                log.warn("现场退货失败：订单不存在或不属于本店铺 - orderNo: {}, shopId: {}", orderNo, shop.getId());
                return Result.error("订单不存在或不属于本店铺");
            }
            
            // 二次验证店铺归属（防止数据篡改）
            if (!order.getShopId().equals(shop.getId())) {
                log.warn("现场退货失败：订单不属于当前店铺 - orderNo: {}, orderShopId: {}, currentShopId: {}", 
                        orderNo, order.getShopId(), shop.getId());
                return Result.error("无权操作该订单");
            }
            
            // 只有已完成的订单才能现场退货
            if (order.getOrderStatus() != 4) {
                return Result.error("只有已完成（已核销）的订单才能现场退货");
            }
            
            // 获取退款金额（使用订单实付金额）
            BigDecimal refundAmount = order.getPayAmount() != null ? order.getPayAmount() : order.getActualAmount();
            
            // 调用创建手动退款接口（退款方式由系统自动原路返回）
            refundService.createManualRefund(
                orderNo,
                order.getUserId(),
                refundAmount,
                reason,
                "商户同意退款"
            );
            
            log.info("现场退货成功 - shopId: {}, orderNo: {}, amount: {}", 
                    shop.getId(), orderNo, refundAmount);
            
            return Result.success("退货退款成功");
            
        } catch (Exception e) {
            log.error("现场退货失败", e);
            return Result.error("退货失败：" + e.getMessage());
        }
    }
    
    // ==================== 订单管理扩展 ====================
    
    /**
     * 订单发货
     */
    @Operation(summary = "订单发货")
    @PostMapping("/orders/{orderId}/deliver")
    public Result<String> deliverOrder(
            @Parameter(description = "订单ID") @PathVariable Long orderId,
            @RequestBody Map<String, Object> params) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        try {
            Integer deliveryType = (Integer) params.get("deliveryType");
            String pickupCode = (String) params.get("pickupCode");
            String logisticsCompany = (String) params.get("logisticsCompany");
            String trackingNumber = (String) params.get("trackingNumber");
            String remark = (String) params.get("remark");
            
            // 验证订单属于该店铺
            Order order = merchantService.getOrderById(orderId);
            if (order == null || !order.getShopId().equals(shop.getId())) {
                return Result.error("无权操作该订单");
            }
            
            // 调用发货服务
            merchantService.deliverOrder(orderId, deliveryType, pickupCode, logisticsCompany, trackingNumber, remark);
            
            log.info("订单发货成功 - shopId: {}, orderId: {}, pickupCode: {}", shop.getId(), orderId, pickupCode);
            return Result.success("发货成功");
            
        } catch (Exception e) {
            log.error("订单发货失败", e);
            return Result.error("发货失败：" + e.getMessage());
        }
    }
    
    /**
     * 完成订单
     */
    @Operation(summary = "完成订单")
    @PostMapping("/orders/{orderId}/finish")
    public Result<String> finishOrder(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        try {
            // 验证订单属于该店铺
            Order order = merchantService.getOrderById(orderId);
            if (order == null || !order.getShopId().equals(shop.getId())) {
                return Result.error("无权操作该订单");
            }
            
            // 调用完成订单服务
            merchantService.finishOrder(orderId);
            
            log.info("订单完成成功 - shopId: {}, orderId: {}", shop.getId(), orderId);
            return Result.success("订单已完成");
            
        } catch (Exception e) {
            log.error("完成订单失败", e);
            return Result.error("操作失败：" + e.getMessage());
        }
    }
    
    /**
     * 取消订单
     */
    @Operation(summary = "取消订单")
    @PostMapping("/orders/{orderId}/cancel")
    public Result<String> cancelOrder(
            @Parameter(description = "订单ID") @PathVariable Long orderId,
            @RequestBody Map<String, String> params) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        try {
            String reason = params.get("reason");
            
            // 验证订单属于该店铺
            Order order = merchantService.getOrderById(orderId);
            if (order == null || !order.getShopId().equals(shop.getId())) {
                return Result.error("无权操作该订单");
            }
            
            // 调用取消订单服务
            merchantService.cancelOrder(orderId, reason);
            
            log.info("订单取消成功 - shopId: {}, orderId: {}, reason: {}", shop.getId(), orderId, reason);
            return Result.success("订单已取消");
            
        } catch (Exception e) {
            log.error("取消订单失败", e);
            return Result.error("操作失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取订单详情
     */
    @Operation(summary = "获取订单详情")
    @GetMapping("/orders/{orderId}")
    public Result<OrderVO> getOrderDetail(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        try {
            // 获取订单详情（包含商品列表）
            OrderVO orderVO = orderManagementService.getOrderDetailById(orderId);
            
            if (orderVO == null) {
                return Result.error("订单不存在");
            }
            
            if (!orderVO.getShopId().equals(shop.getId())) {
                return Result.error("无权查看该订单");
            }
            
            return Result.success(orderVO);
            
        } catch (Exception e) {
            log.error("获取订单详情失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据订单号获取订单详情（用于现场退货前预览）
     */
    @Operation(summary = "根据订单号获取订单详情")
    @GetMapping("/orders/by-no/{orderNo}")
    public Result<OrderVO> getOrderDetailByNo(
            @Parameter(description = "订单号") @PathVariable String orderNo) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        try {
            // 根据订单号和店铺ID精确查询
            Order order = merchantService.getOrderByNoAndShopId(orderNo, shop.getId());
            
            if (order == null) {
                return Result.error("订单不存在或不属于本店铺");
            }
            
            // 获取完整订单详情（包含商品列表）
            OrderVO orderVO = orderManagementService.getOrderDetailById(order.getId());
            
            return Result.success(orderVO);
            
        } catch (Exception e) {
            log.error("根据订单号获取订单详情失败 - orderNo: {}", orderNo, e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }
    
    // ==================== 商户资料管理 ====================
    
    /**
     * 获取商户资料信息（包含待审核变更）
     */
    @Operation(summary = "获取商户资料信息")
    @GetMapping("/shop/info")
    public Result<ShopInfoVO> getShopInfoDetail() {
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        try {
            ShopInfoVO shopInfo = shopAuditService.getShopInfo(shop.getId());
            return Result.success(shopInfo);
        } catch (Exception e) {
            log.error("获取商户资料失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 提交商户资料变更（需审核）
     */
    @Operation(summary = "提交商户资料变更")
    @PutMapping("/shop/update")
    public Result<Map<String, Object>> updateShopInfo(@RequestBody ShopUpdateDTO dto) {
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        try {
            Long auditLogId = shopAuditService.submitShopUpdate(shop.getId(), userId, dto);
            
            Map<String, Object> result = new HashMap<>();
            result.put("auditLogId", auditLogId);
            result.put("needAudit", true);
            result.put("message", "资料已提交审核，请等待管理员审核");
            
            log.info("商户提交资料变更 - shopId: {}, userId: {}, auditLogId: {}", 
                    shop.getId(), userId, auditLogId);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("提交资料变更失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取商户审核历史
     */
    @Operation(summary = "获取审核历史")
    @GetMapping("/shop/audit-history")
    public Result<Page<com.mallmember.entity.ShopAuditLog>> getAuditHistory(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer pageSize) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        try {
            Page<com.mallmember.entity.ShopAuditLog> history = 
                    shopAuditService.getAuditHistory(shop.getId(), page, pageSize);
            return Result.success(history);
        } catch (Exception e) {
            log.error("获取审核历史失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }
    
    // ==================== 优惠券管理 ====================
    
    /**
     * 获取商户优惠券列表
     */
    @Operation(summary = "获取商户优惠券列表")
    @GetMapping("/coupons")
    public Result<MerchantCouponPageVO> getMerchantCoupons(
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "类型：CASH-代金券，DISCOUNT-折扣券") @RequestParam(required = false) String type,
            @Parameter(description = "状态：0-禁用，1-启用") @RequestParam(required = false) Integer status,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") Integer pageSize) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        Page<Coupon> couponPage = new Page<>(page, pageSize);
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Coupon> queryWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        
        // 只查询本店铺的优惠券
        queryWrapper.eq("shop_id", shop.getId());
        queryWrapper.eq("coupon_category", "SHOP"); // 店铺券
        
        log.info("🔍 查询条件 - shop_id: {}, coupon_category: SHOP, keyword: {}, type: {}, status: {}", 
                shop.getId(), keyword, type, status);
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.like("name", keyword);
        }
        
        if (type != null && !type.trim().isEmpty()) {
            queryWrapper.eq("type", type);
        }
        
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        // 不需要手动添加deleted=0，MyBatis Plus的逻辑删除会自动处理
        queryWrapper.orderByDesc("create_time");
        
        Page<Coupon> result = couponService.page(couponPage, queryWrapper);
        log.info("✅ 查询结果 - total: {}, records: {}", result.getTotal(), result.getRecords().size());
        
        // 计算统计数据（基于相同的筛选条件）
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Coupon> statsWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        statsWrapper.eq("shop_id", shop.getId());
        statsWrapper.eq("coupon_category", "SHOP");
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            statsWrapper.like("name", keyword);
        }
        if (type != null && !type.trim().isEmpty()) {
            statsWrapper.eq("type", type);
        }
        if (status != null) {
            statsWrapper.eq("status", status);
        }
        
        // 查询启用中的数量
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Coupon> activeWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        activeWrapper.eq("shop_id", shop.getId());
        activeWrapper.eq("coupon_category", "SHOP");
        activeWrapper.eq("status", 1);
        if (keyword != null && !keyword.trim().isEmpty()) {
            activeWrapper.like("name", keyword);
        }
        if (type != null && !type.trim().isEmpty()) {
            activeWrapper.eq("type", type);
        }
        
        long activeCount = couponService.count(activeWrapper);
        
        // 查询已领取总数（需要对receivedCount字段求和）
        List<Coupon> allCoupons = couponService.list(statsWrapper);
        long receivedTotal = allCoupons.stream()
            .mapToLong(c -> c.getReceivedCount() != null ? c.getReceivedCount() : 0)
            .sum();
        
        // 构建返回结果
        MerchantCouponPageVO vo = new MerchantCouponPageVO();
        vo.setPage(result);
        
        MerchantCouponPageVO.CouponStats stats = new MerchantCouponPageVO.CouponStats();
        stats.setTotal(result.getTotal());
        stats.setActive(activeCount);
        stats.setReceived(receivedTotal);
        vo.setStats(stats);
        
        log.info("📊 统计数据 - 总数: {}, 启用中: {}, 已领取: {}", stats.getTotal(), stats.getActive(), stats.getReceived());
        
        return Result.success(vo);
    }
    
    /**
     * 创建商户优惠券
     */
    @Operation(summary = "创建商户优惠券")
    @PostMapping("/coupons")
    public Result<Coupon> createMerchantCoupon(@RequestBody Coupon coupon) {
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        // 设置商户信息
        coupon.setShopId(shop.getId());
        coupon.setShopName(shop.getShopName());
        coupon.setCouponCategory("SHOP"); // 强制设置为店铺券
        
        // 生成优惠券代码
        if (coupon.getCouponCode() == null || coupon.getCouponCode().trim().isEmpty()) {
            coupon.setCouponCode(generateCouponCode(shop.getId()));
        }
        
        // 设置初始值
        if (coupon.getReceivedCount() == null) {
            coupon.setReceivedCount(0);
        }
        if (coupon.getUsedCount() == null) {
            coupon.setUsedCount(0);
        }
        if (coupon.getStatus() == null) {
            coupon.setStatus(0); // 默认禁用，需要管理员启用
        }
        if (coupon.getDeleted() == null) {
            coupon.setDeleted(0);
        }
        
        boolean success = couponService.save(coupon);
        
        if (success) {
            log.info("商户创建优惠券 - shopId: {}, couponId: {}, name: {}", 
                    shop.getId(), coupon.getId(), coupon.getName());
            return Result.success(coupon);
        } else {
            return Result.error("创建优惠券失败");
        }
    }
    
    /**
     * 更新商户优惠券
     */
    @Operation(summary = "更新商户优惠券")
    @PutMapping("/coupons/{couponId}")
    public Result<String> updateMerchantCoupon(
            @Parameter(description = "优惠券ID") @PathVariable Long couponId,
            @RequestBody Coupon coupon) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        // 验证优惠券是否属于该商户
        Coupon existingCoupon = couponService.getById(couponId);
        if (existingCoupon == null) {
            return Result.error("优惠券不存在");
        }
        
        if (!existingCoupon.getShopId().equals(shop.getId())) {
            return Result.error("无权操作该优惠券");
        }
        
        coupon.setId(couponId);
        coupon.setShopId(shop.getId());
        coupon.setShopName(shop.getShopName());
        
        boolean success = couponService.updateById(coupon);
        return success ? Result.success("优惠券更新成功") : Result.error("优惠券更新失败");
    }
    
    /**
     * 删除商户优惠券
     */
    @Operation(summary = "删除商户优惠券")
    @DeleteMapping("/coupons/{couponId}")
    public Result<String> deleteMerchantCoupon(@Parameter(description = "优惠券ID") @PathVariable Long couponId) {
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        // 验证优惠券是否属于该商户
        Coupon coupon = couponService.getById(couponId);
        if (coupon == null) {
            return Result.error("优惠券不存在");
        }
        
        if (!coupon.getShopId().equals(shop.getId())) {
            return Result.error("无权操作该优惠券");
        }
        
        boolean success = couponService.removeById(couponId);
        
        log.info("商户删除优惠券 - shopId: {}, couponId: {}", shop.getId(), couponId);
        return success ? Result.success("优惠券删除成功") : Result.error("优惠券删除失败");
    }
    
    /**
     * 更新优惠券状态
     */
    @Operation(summary = "更新优惠券状态")
    @PutMapping("/coupons/{couponId}/status")
    public Result<String> updateCouponStatus(
            @Parameter(description = "优惠券ID") @PathVariable Long couponId,
            @RequestBody Map<String, Integer> requestBody) {
        
        Integer status = requestBody.get("status");
        if (status == null) {
            return Result.error("状态参数不能为空");
        }
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        // 验证优惠券是否属于该商户
        Coupon coupon = couponService.getById(couponId);
        if (coupon == null) {
            return Result.error("优惠券不存在");
        }
        
        if (!coupon.getShopId().equals(shop.getId())) {
            return Result.error("无权操作该优惠券");
        }
        
        coupon.setStatus(status);
        boolean success = couponService.updateById(coupon);
        
        String statusText = status == 1 ? "启用" : "禁用";
        return success ? Result.success("优惠券" + statusText + "成功") : Result.error("优惠券" + statusText + "失败");
    }
    
    // ==================== 喵街好价管理 ====================
    
    /**
     * 获取商户中恒好价列表
     */
    @Operation(summary = "获取商户中恒好价列表")
    @GetMapping("/good-price")
    public Result<MerchantGoodPricePageVO> getMerchantGoodPriceList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "关键词搜索") @RequestParam(required = false) String keyword,
            @Parameter(description = "促销类型") @RequestParam(required = false) String promotionType,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        
        log.info("🔍 查询条件 - shop_id: {}, keyword: {}, promotionType: {}, status: {}", shop.getId(), keyword, promotionType, status);
        
        // 构建查询条件
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<GoodPrice> queryWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        queryWrapper.eq("shop_id", shop.getId());
        
        // 关键词搜索（商品名称模糊匹配）
        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.like("product_name", keyword.trim());
        }
        if (promotionType != null && !promotionType.trim().isEmpty()) {
            queryWrapper.eq("promotion_type", promotionType);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        // 按排序字段和创建时间排序
        queryWrapper.orderByAsc("sort_order").orderByDesc("create_time");
        
        // 分页查询
        Page<GoodPrice> pageParam = new Page<>(current, size);
        Page<GoodPrice> result = goodPriceService.page(pageParam, queryWrapper);
        
        log.info("✅ 查询结果 - total: {}, records: {}", result.getTotal(), result.getRecords().size());
        
        // 计算统计数据
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<GoodPrice> statsWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        statsWrapper.eq("shop_id", shop.getId());
        
        // 总数
        long totalCount = goodPriceService.count(statsWrapper);
        
        // 上架数量
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<GoodPrice> activeWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        activeWrapper.eq("shop_id", shop.getId());
        activeWrapper.eq("status", 1);
        long activeCount = goodPriceService.count(activeWrapper);
        
        // 已售数量（求和）
        List<GoodPrice> allGoodPrices = goodPriceService.list(statsWrapper);
        long soldCount = allGoodPrices.stream()
            .mapToLong(gp -> gp.getTotalSold() != null ? gp.getTotalSold() : 0)
            .sum();
        
        // 构建返回结果
        MerchantGoodPricePageVO vo = new MerchantGoodPricePageVO();
        vo.setPage(result);
        
        MerchantGoodPricePageVO.GoodPriceStats stats = new MerchantGoodPricePageVO.GoodPriceStats();
        stats.setTotal(totalCount);
        stats.setActive(activeCount);
        stats.setSold(soldCount);
        vo.setStats(stats);
        
        log.info("📊 统计数据 - 总数: {}, 上架: {}, 已售: {}", stats.getTotal(), stats.getActive(), stats.getSold());
        
        return Result.success(vo);
    }
    
    // ==================== 数据统计 ====================
    
    /**
     * 获取商户数据统计
     */
    @Operation(summary = "获取商户数据统计")
    @GetMapping("/stats")
    public Result<MerchantStatsVO> getMerchantStats(
            @Parameter(description = "开始日期") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) String endDate,
            @Parameter(description = "时间周期") @RequestParam(defaultValue = "today") String period) {
        
        Long userId = UserContext.getUserId();
        log.info("📊 商户统计请求 - userId: {}, period: {}", userId, period);
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        log.info("📊 商户信息 - shopId: {}", shop.getId());
        
        MerchantStatsVO stats = merchantService.getMerchantStats(shop.getId(), startDate, endDate, period);
        
        return Result.success(stats);
    }
    
    /**
     * 生成优惠券代码
     */
    private String generateCouponCode(Long shopId) {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder code = new StringBuilder();
        java.util.Random random = new java.util.Random();
        
        // 格式：SHOP{shopId}-XXXX-XXXX
        code.append("SHOP").append(shopId).append("-");
        
        for (int i = 0; i < 2; i++) {
            if (i > 0) {
                code.append("-");
            }
            for (int j = 0; j < 4; j++) {
                code.append(chars.charAt(random.nextInt(chars.length())));
            }
        }
        
        return code.toString();
    }
    
    // ==================== 商户入驻申请 ====================
    
    /**
     * 获取入驻申请状态
     */
    @Operation(summary = "获取入驻申请状态")
    @GetMapping("/apply/status")
    public Result<Map<String, Object>> getApplyStatus() {
        Long userId = UserContext.getUserId();
        
        // 先检查是否已经是商户
        if (merchantService.isMerchantUser(userId)) {
            MemberUser user = memberUserMapper.selectById(userId);
            Map<String, Object> result = new HashMap<>();
            result.put("status", "approved");
            result.put("message", "您已是商户");
            result.put("shopId", user.getShopId());
            return Result.success(result);
        }
        
        // 查询最新的申请记录
        QueryWrapper<ShopApply> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("create_time");
        queryWrapper.last("LIMIT 1");
        
        ShopApply apply = shopApplyMapper.selectOne(queryWrapper);
        
        Map<String, Object> result = new HashMap<>();
        
        if (apply == null) {
            result.put("status", "none");
            result.put("message", "未提交过申请");
        } else {
            switch (apply.getStatus()) {
                case 0:
                    result.put("status", "pending");
                    result.put("message", "审核中");
                    result.put("id", apply.getId());  // 申请ID，用于补充资料
                    result.put("shopName", apply.getShopName());
                    result.put("applyTime", apply.getCreateTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                    // 返回图片字段，用于前端判断是否需要补充资料
                    result.put("businessLicense", apply.getBusinessLicense());
                    result.put("storefrontImage", apply.getStorefrontImage());
                    result.put("shopLogo", apply.getShopLogo());
                    break;
                case 1:
                    // 检查店铺是否还存在且正常营业
                    Shop shop = apply.getShopId() != null ? merchantService.getShopById(apply.getShopId()) : null;
                    if (shop != null && shop.getDeleted() == 0 && shop.getStatus() == 1) {
                        result.put("status", "approved");
                        result.put("message", "审核通过");
                        result.put("shopId", apply.getShopId());
                    } else {
                        // 店铺已被删除或停业，允许重新申请
                        result.put("status", "none");
                        result.put("message", "店铺已停业或被删除，请重新申请");
                    }
                    break;
                case 2:
                    result.put("status", "rejected");
                    result.put("message", "审核未通过");
                    result.put("rejectReason", apply.getRejectReason());
                    break;
                default:
                    result.put("status", "none");
            }
        }
        
        return Result.success(result);
    }
    
    /**
     * 提交入驻申请
     */
    @Operation(summary = "提交入驻申请")
    @PostMapping("/apply")
    public Result<String> submitApply(@RequestBody ShopApplyDTO dto) {
        Long userId = UserContext.getUserId();
        
        // 检查是否已经是商户
        if (merchantService.isMerchantUser(userId)) {
            return Result.error("您已是商户，无需重复申请");
        }
        
        // 检查是否有待审核的申请
        QueryWrapper<ShopApply> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("status", 0);
        
        Long pendingCount = shopApplyMapper.selectCount(queryWrapper);
        if (pendingCount > 0) {
            return Result.error("您已有待审核的申请，请耐心等待");
        }
        
        // 创建新的申请记录
        ShopApply apply = new ShopApply();
        apply.setUserId(userId);
        apply.setShopName(dto.getShopName());
        apply.setCategory(dto.getCategory());
        apply.setCategoryId(dto.getCategoryId());
        apply.setAddress(dto.getAddress());           // 店铺地址
        apply.setFloor(dto.getFloor());               // 楼层
        apply.setDetailLocation(dto.getDetailLocation()); // 详细位置
        apply.setLocation(dto.getLocation());         // 拼接位置
        apply.setPhone(dto.getPhone());
        apply.setBusinessHours(dto.getBusinessHours());
        apply.setDescription(dto.getDescription());
        apply.setBusinessLicense(dto.getBusinessLicense());
        apply.setStorefrontImage(dto.getStorefrontImage());
        apply.setShopLogo(dto.getShopLogo());
        apply.setContactName(dto.getContactName());
        apply.setIdCard(dto.getIdCard());
        apply.setStatus(0); // 待审核
        apply.setCreateTime(java.time.LocalDateTime.now());
        apply.setUpdateTime(java.time.LocalDateTime.now());
        
        int rows = shopApplyMapper.insert(apply);
        
        if (rows > 0) {
            log.info("商户入驻申请提交成功 - userId: {}, shopName: {}", userId, dto.getShopName());
            return Result.success("申请提交成功，请等待审核");
        } else {
            return Result.error("申请提交失败，请稍后重试");
        }
    }
    
    /**
     * 检查可认领的入驻申请
     * 根据用户手机号匹配userId=0的ShopApply记录
     */
    @Operation(summary = "检查可认领的入驻申请")
    @GetMapping("/apply/check-claimable")
    public Result<java.util.List<ShopApply>> checkClaimableApplies() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        MemberUser user = memberUserMapper.selectById(userId);
        if (user == null || user.getPhone() == null || user.getPhone().isEmpty()) {
            return Result.success(new java.util.ArrayList<>());
        }
        
        // 查找手机号匹配且userId=0的待审核申请
        QueryWrapper<ShopApply> wrapper = new QueryWrapper<>();
        wrapper.eq("phone", user.getPhone())
               .eq("user_id", 0)
               .eq("status", 0);
        
        java.util.List<ShopApply> claimableApplies = shopApplyMapper.selectList(wrapper);
        
        log.info("检查可认领申请 - userId: {}, phone: {}, 找到: {} 个", 
                userId, user.getPhone(), claimableApplies.size());
        
        return Result.success(claimableApplies);
    }
    
    /**
     * 认领入驻申请
     * 将ShopApply的userId从0更新为当前用户
     */
    @Operation(summary = "认领入驻申请")
    @PostMapping("/apply/{applyId}/claim")
    public Result<String> claimApply(@PathVariable Long applyId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        ShopApply apply = shopApplyMapper.selectById(applyId);
        if (apply == null) {
            return Result.error("申请不存在");
        }
        
        // 检查是否是待认领的申请
        if (apply.getUserId() != null && apply.getUserId() != 0) {
            return Result.error("该申请已被认领");
        }
        
        // 检查手机号是否匹配
        MemberUser user = memberUserMapper.selectById(userId);
        if (user == null || user.getPhone() == null) {
            return Result.error("用户信息不完整");
        }
        
        if (!user.getPhone().equals(apply.getPhone())) {
            return Result.error("手机号不匹配，无法认领");
        }
        
        // 更新申请的userId
        apply.setUserId(userId);
        apply.setUpdateTime(java.time.LocalDateTime.now());
        shopApplyMapper.updateById(apply);
        
        log.info("认领入驻申请成功 - applyId: {}, userId: {}, shopName: {}", 
                applyId, userId, apply.getShopName());
        
        return Result.success("认领成功，请补充店铺照片后提交审核");
    }
    
    /**
     * 补充入驻申请的图片
     */
    @Operation(summary = "补充入驻申请图片")
    @PutMapping("/apply/{applyId}/images")
    public Result<String> updateApplyImages(
            @PathVariable Long applyId,
            @RequestBody Map<String, String> images) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        ShopApply apply = shopApplyMapper.selectById(applyId);
        if (apply == null) {
            return Result.error("申请不存在");
        }
        
        // 检查是否是当前用户的申请
        if (!userId.equals(apply.getUserId())) {
            return Result.error("无权限操作此申请");
        }
        
        // 检查申请状态
        if (apply.getStatus() != 0) {
            return Result.error("申请已处理，无法修改");
        }
        
        // 更新图片字段
        if (images.containsKey("businessLicense")) {
            apply.setBusinessLicense(images.get("businessLicense"));
        }
        if (images.containsKey("storefrontImage")) {
            apply.setStorefrontImage(images.get("storefrontImage"));
        }
        if (images.containsKey("shopLogo")) {
            apply.setShopLogo(images.get("shopLogo"));
        }
        
        apply.setUpdateTime(java.time.LocalDateTime.now());
        shopApplyMapper.updateById(apply);
        
        log.info("补充入驻申请图片成功 - applyId: {}, userId: {}", applyId, userId);
        
        return Result.success("图片上传成功");
    }
    
    /**
     * 获取入驻申请详情
     */
    @Operation(summary = "获取入驻申请详情")
    @GetMapping("/apply/{applyId}")
    public Result<ShopApply> getApplyDetail(@PathVariable Long applyId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        ShopApply apply = shopApplyMapper.selectById(applyId);
        if (apply == null) {
            return Result.error("申请不存在");
        }
        
        // 检查权限：只能查看自己的申请或待认领的申请
        if (!userId.equals(apply.getUserId()) && apply.getUserId() != 0) {
            return Result.error("无权限查看此申请");
        }
        
        return Result.success(apply);
    }
    
    // ==================== 招聘管理 ====================
    
    /**
     * 发布招聘
     */
    @Operation(summary = "发布招聘")
    @PostMapping("/recruitment")
    public Result<JobRecruitment> publishRecruitment(@RequestBody JobRecruitment recruitment) {
        Long userId = UserContext.getUserId();
        Shop shop = merchantService.getMerchantShop(userId);
        if (shop == null) {
            return Result.error("店铺信息不存在");
        }
        
        JobRecruitment result = recruitmentService.publish(shop.getId(), recruitment);
        return Result.success(result);
    }
    
    /**
     * 更新招聘
     */
    @Operation(summary = "更新招聘")
    @PutMapping("/recruitment/{id}")
    public Result<Void> updateRecruitment(@PathVariable Long id, @RequestBody JobRecruitment recruitment) {
        Long userId = UserContext.getUserId();
        Shop shop = merchantService.getMerchantShop(userId);
        if (shop == null) {
            return Result.error("店铺信息不存在");
        }
        
        recruitment.setId(id);
        boolean result = recruitmentService.updateByMerchant(shop.getId(), recruitment);
        return result ? Result.success() : Result.error("更新失败");
    }
    
    /**
     * 下架招聘
     */
    @Operation(summary = "下架招聘")
    @DeleteMapping("/recruitment/{id}")
    public Result<Void> offlineRecruitment(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        Shop shop = merchantService.getMerchantShop(userId);
        if (shop == null) {
            return Result.error("店铺信息不存在");
        }
        
        boolean result = recruitmentService.offlineByMerchant(shop.getId(), id);
        return result ? Result.success() : Result.error("操作失败");
    }
    
    /**
     * 我的招聘列表
     */
    @Operation(summary = "我的招聘列表")
    @GetMapping("/recruitment")
    public Result<IPage<JobRecruitment>> myRecruitmentList(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Long userId = UserContext.getUserId();
        Shop shop = merchantService.getMerchantShop(userId);
        if (shop == null) {
            return Result.error("店铺信息不存在");
        }
        
        IPage<JobRecruitment> result = recruitmentService.getMerchantPage(shop.getId(), status, page, size);
        return Result.success(result);
    }
    
    // ==================== 结算管理 ====================
    
    /**
     * 获取结算统计数据
     */
    @Operation(summary = "获取结算统计数据")
    @GetMapping("/settlement/stats")
    public Result<Map<String, Object>> getSettlementStats() {
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        if (shop == null) {
            return Result.error("店铺信息不存在");
        }
        
        Map<String, Object> stats = settlementService.getSettlementStats(shop.getId());
        return Result.success(stats);
    }
    
    /**
     * 获取结算明细记录
     */
    @Operation(summary = "获取结算明细记录")
    @GetMapping("/settlement/records")
    public Result<Map<String, Object>> getSettlementRecords(
            @Parameter(description = "记录类型：INCOME-收入，WITHDRAW-提现，REFUND-退款") @RequestParam(required = false) String recordType,
            @Parameter(description = "开始日期") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) String endDate,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") Integer pageSize) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        if (shop == null) {
            return Result.error("店铺信息不存在");
        }
        
        Map<String, Object> result = settlementService.getSettlementRecords(
            shop.getId(), recordType, startDate, endDate, page, pageSize);
        return Result.success(result);
    }
    
    /**
     * 申请提现
     */
    @Operation(summary = "申请提现")
    @PostMapping("/settlement/withdraw")
    public Result<Map<String, Object>> applyWithdraw(@RequestBody Map<String, Object> params) {
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        if (shop == null) {
            return Result.error("店铺信息不存在");
        }
        
        try {
            BigDecimal amount = new BigDecimal(params.get("amount").toString());
            
            // 最低提现金额限制
            if (amount.compareTo(new BigDecimal("1")) < 0) {
                return Result.error("最低提现金额为1元");
            }
            
            // 获取用户的openid（用于微信转账）
            MemberUser user = memberUserMapper.selectById(userId);
            String openid = user != null ? user.getOpenid() : null;
            
            if (openid == null || openid.isEmpty()) {
                return Result.error("未绑定微信，无法提现");
            }
            
            var withdrawRecord = settlementService.applyWithdraw(shop.getId(), userId, amount, openid);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("withdrawNo", withdrawRecord.getWithdrawNo());
            result.put("amount", withdrawRecord.getAmount());
            result.put("status", withdrawRecord.getStatus());
            result.put("message", "提现申请已提交，预计1-3个工作日到账");
            
            return Result.success(result);
        } catch (RuntimeException e) {
            log.error("申请提现失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取提现记录
     */
    @Operation(summary = "获取提现记录")
    @GetMapping("/settlement/withdraw-records")
    public Result<Map<String, Object>> getWithdrawRecords(
            @Parameter(description = "状态：0-待处理，1-处理中，2-成功，3-失败") @RequestParam(required = false) Integer status,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") Integer pageSize) {
        
        Long userId = UserContext.getUserId();
        
        if (!merchantService.isMerchantUser(userId)) {
            return Result.error("您不是商户用户");
        }
        
        Shop shop = merchantService.getMerchantShop(userId);
        if (shop == null) {
            return Result.error("店铺信息不存在");
        }
        
        Map<String, Object> result = settlementService.getWithdrawRecords(shop.getId(), status, page, pageSize);
        return Result.success(result);
    }
}
