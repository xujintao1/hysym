package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.entity.Brand;
import com.mallmember.entity.Category;
import com.mallmember.entity.Coupon;
import com.mallmember.entity.Product;
import com.mallmember.entity.PointsRecord;
import com.mallmember.mapper.PointsRecordMapper;
import com.mallmember.service.*;
import com.mallmember.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 小程序API控制器
 * 专门为微信小程序提供数据接口
 */
@Tag(name = "小程序API", description = "微信小程序专用API接口")
@RestController
@RequestMapping({"/api/miniprogram", "/api/mini"})  // 支持两种路径
public class MiniProgramController {

    @Autowired
    private IUserService userService;
    
    @Autowired
    private ICategoryService categoryService;
    
    @Autowired
    private IBrandService brandService;
    
    @Autowired
    private ICouponService couponService;
    
    @Autowired
    private IProductService productService;
    
    @Autowired
    private ProductService productServiceExt; // 用于调用fillSingleProductActivityPrice等扩展方法
    
    @Autowired
    private PointsRecordMapper pointsRecordMapper;

    @Operation(summary = "获取首页完整数据")
    @GetMapping("/home")
    public Result<Map<String, Object>> getHomeData() {
        Map<String, Object> homeData = new HashMap<>();
        
        // 导航分类（15个功能模块）
        List<Category> navCategories = categoryService.getNavCategories();
        homeData.put("navItems", navCategories);
        
        // 品牌精选（10个品牌）
        List<Brand> featuredBrands = brandService.getFeaturedBrands(10);
        homeData.put("brands", featuredBrands);
        
        // 新人福利券（3张券）
        List<Coupon> newbieCoupons = couponService.getNewbieCoupons();
        homeData.put("newbieCoupons", newbieCoupons);
        
        // 场景服务分类（5个二次元标签）
        List<Category> sceneCategories = categoryService.getSceneCategories();
        homeData.put("animeTags", sceneCategories);
        
        // 推荐商品（4个商品）
        Map<String, Object> recommendProducts = productService.getRecommendProducts(4);
        homeData.put("products", recommendProducts.get("records"));
        
        // 好价商品（3个商品）
        Map<String, Object> goodPriceProducts = productService.getProductsByType("good_price", 1, 3);
        homeData.put("goodPriceProducts", goodPriceProducts.get("records"));
        
        // 拼团商品（2个商品）
        Map<String, Object> groupBuyProducts = productService.getProductsByType("group_buy", 1, 2);
        homeData.put("groupBuyProducts", groupBuyProducts.get("records"));
        
        // 超级品牌商品（2个商品）
        Map<String, Object> superBrandProducts = productService.getProductsByType("super_brand", 1, 2);
        homeData.put("superBrandProducts", superBrandProducts.get("records"));
        
        return Result.success(homeData);
    }

    @Operation(summary = "获取导航分类列表")
    @GetMapping("/categories/nav")
    public Result<List<Category>> getNavCategories() {
        List<Category> categories = categoryService.getNavCategories();
        return Result.success(categories);
    }

    @Operation(summary = "获取品牌精选列表")
    @GetMapping("/brands/featured")
    public Result<List<Brand>> getFeaturedBrands() {
        List<Brand> brands = brandService.getFeaturedBrands(10);
        return Result.success(brands);
    }

    @Operation(summary = "获取新人券列表")
    @GetMapping("/coupons/newbie")
    public Result<List<Coupon>> getNewbieCoupons() {
        List<Coupon> coupons = couponService.getNewbieCoupons();
        return Result.success(coupons);
    }

    @Operation(summary = "获取推荐商品")
    @GetMapping("/products/recommend")
    public Result<Map<String, Object>> getRecommendProducts(
            @Parameter(description = "商品数量") @RequestParam(defaultValue = "4") Integer limit
    ) {
        Map<String, Object> result = productService.getRecommendProducts(limit);
        return Result.success(result);
    }

    @Operation(summary = "根据类型获取商品列表")
    @GetMapping("/products/type/{type}")
    public Result<Map<String, Object>> getProductsByType(
            @PathVariable String type,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "页大小") @RequestParam(defaultValue = "10") Integer size
    ) {
        Map<String, Object> result = productService.getProductsByType(type, page, size);
        return Result.success(result);
    }

    @Operation(summary = "搜索商品")
    @GetMapping("/products/search")
    public Result<Map<String, Object>> searchProducts(
            @Parameter(description = "搜索关键词") @RequestParam String keyword,
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "品牌ID") @RequestParam(required = false) Long brandId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "页大小") @RequestParam(defaultValue = "10") Integer size
    ) {
        Map<String, Object> result = productService.getProductList(page, size, categoryId, brandId, null, keyword);
        return Result.success(result);
    }

    @Operation(summary = "获取商品详情（包含喵街好价信息）")
    @GetMapping("/products/{id}")
    public Result<ProductVO> getProductDetail(@PathVariable Long id) {
        Product product = productService.getById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }
        
        // 转换为ProductVO，包含喵街好价状态和活动价
        ProductVO productVO = new ProductVO();
        org.springframework.beans.BeanUtils.copyProperties(product, productVO);
        
        // 填充喵街好价信息（活动价、状态等）
        productServiceExt.fillSingleProductActivityPrice(productVO);
        
        return Result.success(productVO);
    }

    @Operation(summary = "微信小程序登录")
    @PostMapping("/auth/wechat-login")
    public Result<Map<String, Object>> wechatLogin(@RequestBody Map<String, String> request) {
        String openid = request.get("openid");
        String nickname = request.get("nickname");
        String avatar = request.get("avatar");
        
        var user = userService.wechatLogin(openid, nickname, avatar);
        
        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("token", "mock_token_" + user.getId()); // 这里应该生成真实的JWT token
        
        return Result.success(result);
    }

    @Operation(summary = "获取用户信息")
    @GetMapping("/user/{openid}")
    public Result<Map<String, Object>> getUserInfo(@PathVariable String openid) {
        var user = userService.getByOpenid(openid);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        
        // 获取用户的优惠券数量
        Map<String, Object> userCoupons = couponService.getUserCoupons(user.getId(), null, 1, 100);
        result.put("couponCount", ((List<?>) userCoupons.get("records")).size());
        
        return Result.success(result);
    }

    @Operation(summary = "用户领取优惠券")
    @PostMapping("/coupons/{couponId}/claim")
    public Result<String> claimCoupon(
            @PathVariable Long couponId,
            @RequestBody Map<String, String> request
    ) {
        String openid = request.get("openid");
        var user = userService.getByOpenid(openid);
        
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        boolean success = couponService.claimCoupon(user.getId(), couponId);
        return success ? Result.success("优惠券领取成功") : Result.error("领取失败");
    }

    @Operation(summary = "获取场景服务分类")
    @GetMapping("/categories/scene")
    public Result<List<Category>> getSceneCategories() {
        List<Category> categories = categoryService.getSceneCategories();
        return Result.success(categories);
    }

    @Operation(summary = "获取小程序配置信息")
    @GetMapping("/config")
    public Result<Map<String, Object>> getMiniProgramConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("appName", "商贸城会员小程序");
        config.put("version", "1.0.0");
        config.put("apiBaseUrl", "http://localhost:7301/api/miniprogram");
        config.put("features", Map.of(
            "coupon", true,
            "groupBuy", true,
            "points", true,
            "lottery", true,
            "dailyPacket", true
        ));
        
        return Result.success(config);
    }

    @Operation(summary = "获取当前用户积分记录")
    @GetMapping("/points/records")
    public Result<Map<String, Object>> getPointsRecords(
            HttpServletRequest request,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        // 从request中获取当前登录用户ID
        Long userId = (Long) request.getAttribute("userId");
        
        if (userId == null) {
            return Result.error("用户未登录");
        }
        
        // 计算分页参数
        int offset = (page - 1) * pageSize;
        
        // 查询当前用户的积分记录
        List<PointsRecord> records = pointsRecordMapper.selectByUserId(userId, offset, pageSize);
        
        // 查询总记录数
        int total = pointsRecordMapper.countByUserId(userId);
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        
        return Result.success(result);
    }
}
