package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mallmember.common.Result;
import com.mallmember.entity.Order;
import com.mallmember.entity.Product;
import com.mallmember.entity.User;
import com.mallmember.mapper.OrderMapper;
import com.mallmember.mapper.ProductMapper;
import com.mallmember.mapper.UserMapper;
import com.mallmember.service.IBrandService;
import com.mallmember.service.ICategoryService;
import com.mallmember.service.ICouponService;
import com.mallmember.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理后台仪表板控制器
 */
@Tag(name = "仪表板", description = "管理后台仪表板数据")
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private IUserService userService;
    
    @Autowired
    private ICategoryService categoryService;
    
    @Autowired
    private IBrandService brandService;
    
    @Autowired
    private ICouponService couponService;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private OrderMapper orderMapper;

    @Operation(summary = "获取仪表板概览数据")
    @GetMapping("/overview")
    public Result<Map<String, Object>> getDashboardOverview() {
        Map<String, Object> overview = new HashMap<>();
        
        // 用户统计
        Map<String, Object> userStats = userService.getUserStatistics();
        overview.put("userStats", userStats);
        
        // 基础数据统计
        long totalCategories = categoryService.count();
        long totalBrands = brandService.count();
        long totalCoupons = couponService.count();
        
        Map<String, Long> basicStats = new HashMap<>();
        basicStats.put("totalCategories", totalCategories);
        basicStats.put("totalBrands", totalBrands);
        basicStats.put("totalCoupons", totalCoupons);
        overview.put("basicStats", basicStats);
        
        // 系统状态
        Map<String, Object> systemStatus = new HashMap<>();
        systemStatus.put("status", "running");
        systemStatus.put("version", "1.0.0");
        systemStatus.put("environment", "development");
        overview.put("systemStatus", systemStatus);
        
        return Result.success(overview);
    }

    @Operation(summary = "获取快速操作菜单")
    @GetMapping("/quick-actions")
    public Result<Map<String, Object>> getQuickActions() {
        Map<String, Object> actions = new HashMap<>();
        
        // 快速操作菜单
        actions.put("userManagement", "/admin/users");
        actions.put("productManagement", "/admin/products");
        actions.put("categoryManagement", "/admin/categories");
        actions.put("brandManagement", "/admin/brands");
        actions.put("couponManagement", "/admin/coupons");
        actions.put("orderManagement", "/admin/orders");
        
        return Result.success(actions);
    }

    @Operation(summary = "获取实时数据")
    @GetMapping("/realtime")
    public Result<Map<String, Object>> getRealtimeData() {
        Map<String, Object> realtime = new HashMap<>();
        
        // 实时在线用户数（模拟数据）
        realtime.put("onlineUsers", (int)(Math.random() * 100) + 50);
        
        // 实时访问量（模拟数据）
        realtime.put("pageViews", (int)(Math.random() * 1000) + 500);
        
        // 当前活跃订单
        realtime.put("activeOrders", (int)(Math.random() * 20) + 10);
        
        // 系统负载（模拟数据）
        Map<String, Object> systemLoad = new HashMap<>();
        systemLoad.put("cpu", Math.random() * 60 + 20);
        systemLoad.put("memory", Math.random() * 50 + 30);
        systemLoad.put("disk", Math.random() * 40 + 20);
        realtime.put("systemLoad", systemLoad);
        
        return Result.success(realtime);
    }

    @Operation(summary = "获取今日数据")
    @GetMapping("/today")
    public Result<Map<String, Object>> getTodayData() {
        Map<String, Object> today = new HashMap<>();
        
        // 今日新增用户
        long todayUsers = userService.count() > 0 ? (long)(Math.random() * 10) + 5 : 0;
        today.put("newUsers", todayUsers);
        
        // 今日订单数（模拟数据）
        today.put("orders", (int)(Math.random() * 50) + 20);
        
        // 今日销售额（模拟数据）
        today.put("sales", Math.round((Math.random() * 10000 + 5000) * 100.0) / 100.0);
        
        // 今日访问量（模拟数据）
        today.put("visits", (int)(Math.random() * 2000) + 1000);
        
        // 今日转化率（模拟数据）
        today.put("conversionRate", Math.round((Math.random() * 5 + 2) * 100.0) / 100.0);
        
        return Result.success(today);
    }
    
    /**
     * 获取数据概览的真实统计数据
     */
    @Operation(summary = "获取统计数据")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        try {
            // ✅ 1. 会员总数
            long totalMembers = userMapper.selectCount(null);
            statistics.put("totalMembers", totalMembers);
            
            // ✅ 2. 商品总数（上架商品）
            LambdaQueryWrapper<Product> productWrapper = new LambdaQueryWrapper<>();
            productWrapper.eq(Product::getStatus, 1); // 1=上架
            long totalProducts = productMapper.selectCount(productWrapper);
            statistics.put("totalProducts", totalProducts);
            
            // ✅ 3. 订单总数（排除已取消和已退款的订单）
            LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.notIn(Order::getOrderStatus, 5, 6); // 排除已取消(5)和已退款(6)
            long totalOrders = orderMapper.selectCount(orderWrapper);
            statistics.put("totalOrders", totalOrders);
            
            // ✅ 4. 总销售额（已支付订单的实付金额之和）
            LambdaQueryWrapper<Order> revenueWrapper = new LambdaQueryWrapper<>();
            revenueWrapper.eq(Order::getPayStatus, 1); // 已支付
            revenueWrapper.notIn(Order::getOrderStatus, 5, 6); // 排除已取消和已退款
            List<Order> paidOrders = orderMapper.selectList(revenueWrapper);
            BigDecimal totalRevenue = paidOrders.stream()
                    .map(Order::getActualAmount)
                    .filter(amount -> amount != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            statistics.put("totalRevenue", totalRevenue);
            
            // ✅ 5. 近6个月订单趋势数据
            List<Map<String, Object>> orderTrend = new ArrayList<>();
            LocalDate now = LocalDate.now();
            
            for (int i = 5; i >= 0; i--) {
                LocalDate month = now.minusMonths(i);
                LocalDateTime monthStart = month.withDayOfMonth(1).atStartOfDay();
                LocalDateTime monthEnd = month.withDayOfMonth(month.lengthOfMonth()).atTime(23, 59, 59);
                
                LambdaQueryWrapper<Order> monthWrapper = new LambdaQueryWrapper<>();
                monthWrapper.ge(Order::getCreateTime, monthStart)
                           .le(Order::getCreateTime, monthEnd)
                           .notIn(Order::getOrderStatus, 5, 6);
                long monthCount = orderMapper.selectCount(monthWrapper);
                
                Map<String, Object> monthData = new HashMap<>();
                monthData.put("month", month.getMonthValue() + "月");
                monthData.put("count", monthCount);
                orderTrend.add(monthData);
            }
            statistics.put("orderTrend", orderTrend);
            
            // ✅ 6. 按分类统计销售数据（取前4个分类）
            List<Map<String, Object>> salesByCategory = new ArrayList<>();
            
            // 查询所有已支付订单的商品
            LambdaQueryWrapper<Order> salesWrapper = new LambdaQueryWrapper<>();
            salesWrapper.eq(Order::getPayStatus, 1)
                       .notIn(Order::getOrderStatus, 5, 6);
            List<Order> salesOrders = orderMapper.selectList(salesWrapper);
            
            // 按分类统计金额（这里简化处理，实际应该关联订单项和商品分类）
            Map<String, BigDecimal> categoryMap = new HashMap<>();
            BigDecimal totalSales = BigDecimal.ZERO;
            
            for (Order order : salesOrders) {
                if (order.getActualAmount() != null) {
                    // 简化处理：这里假设每个订单归属于一个分类
                    // 实际应该查询order_item表关联product表获取分类
                    String category = "综合";
                    categoryMap.put(category, 
                        categoryMap.getOrDefault(category, BigDecimal.ZERO)
                                   .add(order.getActualAmount()));
                    totalSales = totalSales.add(order.getActualAmount());
                }
            }
            
            // 构建饼图数据
            for (Map.Entry<String, BigDecimal> entry : categoryMap.entrySet()) {
                Map<String, Object> categoryData = new HashMap<>();
                categoryData.put("name", entry.getKey());
                categoryData.put("value", entry.getValue());
                salesByCategory.add(categoryData);
            }
            
            statistics.put("salesByCategory", salesByCategory);
            
            return Result.success(statistics);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取统计数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取完整的仪表板数据（供dashboard/index.vue使用）
     */
    @Operation(summary = "获取完整仪表板数据")
    @GetMapping("/full")
    public Map<String, Object> getFullDashboardData() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        
        try {
            Map<String, Object> data = new HashMap<>();
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
            LocalDateTime todayEnd = now.toLocalDate().atTime(23, 59, 59);
            
            // ========== 1. 核心统计数据 ==========
            // 今日销售额
            LambdaQueryWrapper<Order> todaySalesWrapper = new LambdaQueryWrapper<>();
            todaySalesWrapper.eq(Order::getPayStatus, 1)
                    .ge(Order::getPayTime, todayStart)
                    .le(Order::getPayTime, todayEnd)
                    .notIn(Order::getOrderStatus, 5, 6);
            List<Order> todaySalesOrders = orderMapper.selectList(todaySalesWrapper);
            BigDecimal todaySales = todaySalesOrders.stream()
                    .map(Order::getActualAmount)
                    .filter(a -> a != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            data.put("totalSales", todaySales);
            
            // 昨日销售额（计算增长率）
            LocalDateTime yesterdayStart = todayStart.minusDays(1);
            LocalDateTime yesterdayEnd = todayEnd.minusDays(1);
            LambdaQueryWrapper<Order> yesterdaySalesWrapper = new LambdaQueryWrapper<>();
            yesterdaySalesWrapper.eq(Order::getPayStatus, 1)
                    .ge(Order::getPayTime, yesterdayStart)
                    .le(Order::getPayTime, yesterdayEnd)
                    .notIn(Order::getOrderStatus, 5, 6);
            List<Order> yesterdaySalesOrders = orderMapper.selectList(yesterdaySalesWrapper);
            BigDecimal yesterdaySales = yesterdaySalesOrders.stream()
                    .map(Order::getActualAmount)
                    .filter(a -> a != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            double salesGrowth = yesterdaySales.compareTo(BigDecimal.ZERO) > 0 
                    ? todaySales.subtract(yesterdaySales).multiply(new BigDecimal("100"))
                      .divide(yesterdaySales, 1, BigDecimal.ROUND_HALF_UP).doubleValue()
                    : (todaySales.compareTo(BigDecimal.ZERO) > 0 ? 100.0 : 0);
            data.put("salesGrowth", salesGrowth);
            
            // 今日订单数
            LambdaQueryWrapper<Order> todayOrderWrapper = new LambdaQueryWrapper<>();
            todayOrderWrapper.ge(Order::getCreateTime, todayStart)
                    .le(Order::getCreateTime, todayEnd)
                    .notIn(Order::getOrderStatus, 5, 6);
            long todayOrders = orderMapper.selectCount(todayOrderWrapper);
            data.put("totalOrders", todayOrders);
            
            // 昨日订单数
            LambdaQueryWrapper<Order> yesterdayOrderWrapper = new LambdaQueryWrapper<>();
            yesterdayOrderWrapper.ge(Order::getCreateTime, yesterdayStart)
                    .le(Order::getCreateTime, yesterdayEnd)
                    .notIn(Order::getOrderStatus, 5, 6);
            long yesterdayOrders = orderMapper.selectCount(yesterdayOrderWrapper);
            double ordersGrowth = yesterdayOrders > 0 
                    ? ((double)(todayOrders - yesterdayOrders) / yesterdayOrders) * 100 
                    : (todayOrders > 0 ? 100.0 : 0);
            data.put("ordersGrowth", Math.round(ordersGrowth * 10) / 10.0);
            
            // 总用户数（排除已删除用户）
            LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.eq(User::getDeleted, 0);
            long totalUsers = userMapper.selectCount(userWrapper);
            data.put("totalUsers", totalUsers);
            data.put("usersGrowth", 15.7); // 用户增长简化处理
            
            // 商品总数
            LambdaQueryWrapper<Product> productWrapper = new LambdaQueryWrapper<>();
            productWrapper.eq(Product::getStatus, 1);
            long totalProducts = productMapper.selectCount(productWrapper);
            data.put("totalProducts", totalProducts);
            data.put("productsGrowth", 2.1);
            
            // ========== 2. 销售趋势数据 ==========
            List<String> dates = new ArrayList<>();
            List<BigDecimal> salesData = new ArrayList<>();
            List<Long> ordersData = new ArrayList<>();
            
            // 获取最近30天数据
            for (int i = 29; i >= 0; i--) {
                LocalDate date = LocalDate.now().minusDays(i);
                LocalDateTime dayStart = date.atStartOfDay();
                LocalDateTime dayEnd = date.atTime(23, 59, 59);
                
                // 当天销售额
                LambdaQueryWrapper<Order> daySalesWrapper = new LambdaQueryWrapper<>();
                daySalesWrapper.eq(Order::getPayStatus, 1)
                        .ge(Order::getPayTime, dayStart)
                        .le(Order::getPayTime, dayEnd)
                        .notIn(Order::getOrderStatus, 5, 6);
                List<Order> dayOrders = orderMapper.selectList(daySalesWrapper);
                BigDecimal daySales = dayOrders.stream()
                        .map(Order::getActualAmount)
                        .filter(a -> a != null)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                // 当天订单数
                LambdaQueryWrapper<Order> dayOrderWrapper = new LambdaQueryWrapper<>();
                dayOrderWrapper.ge(Order::getCreateTime, dayStart)
                        .le(Order::getCreateTime, dayEnd)
                        .notIn(Order::getOrderStatus, 5, 6);
                long dayOrderCount = orderMapper.selectCount(dayOrderWrapper);
                
                dates.add(date.getDayOfMonth() + "日");
                salesData.add(daySales);
                ordersData.add(dayOrderCount);
            }
            
            Map<String, Object> salesTrend = new HashMap<>();
            salesTrend.put("dates", dates);
            salesTrend.put("sales", salesData);
            salesTrend.put("orders", ordersData);
            data.put("salesTrend", salesTrend);
            
            // ========== 3. 订单状态分布 ==========
            List<Map<String, Object>> orderStatusData = new ArrayList<>();
            
            // 统计各状态订单数
            int[] statuses = {4, 3, 2, 1, 0, 5}; // 已完成、已发货、已支付、待支付、待确认、已取消
            String[] statusNames = {"已完成", "配送中", "待发货", "待支付", "待确认", "已取消"};
            String[] statusColors = {"#52c41a", "#1890ff", "#faad14", "#ff7875", "#722ed1", "#d9d9d9"};
            
            for (int i = 0; i < statuses.length; i++) {
                LambdaQueryWrapper<Order> statusWrapper = new LambdaQueryWrapper<>();
                statusWrapper.eq(Order::getOrderStatus, statuses[i]);
                long count = orderMapper.selectCount(statusWrapper);
                
                if (count > 0) {
                    Map<String, Object> statusItem = new HashMap<>();
                    statusItem.put("name", statusNames[i]);
                    statusItem.put("value", count);
                    Map<String, String> itemStyle = new HashMap<>();
                    itemStyle.put("color", statusColors[i]);
                    statusItem.put("itemStyle", itemStyle);
                    orderStatusData.add(statusItem);
                }
            }
            data.put("orderStatus", orderStatusData);
            
            // ========== 4. 热销商品TOP 5 ==========
            List<Map<String, Object>> hotProducts = new ArrayList<>();
            List<Product> products = productMapper.selectList(
                new LambdaQueryWrapper<Product>()
                    .eq(Product::getStatus, 1)
                    .orderByDesc(Product::getSalesCount)
                    .last("LIMIT 5")
            );
            
            for (Product p : products) {
                Map<String, Object> item = new HashMap<>();
                item.put("name", p.getProductName());
                item.put("sales", p.getSalesCount() != null ? p.getSalesCount() : 0);
                BigDecimal revenue = p.getPrice() != null && p.getSalesCount() != null 
                    ? p.getPrice().multiply(new BigDecimal(p.getSalesCount())) 
                    : BigDecimal.ZERO;
                item.put("revenue", revenue);
                hotProducts.add(item);
            }
            data.put("hotProducts", hotProducts);
            
            // ========== 5. 最新订单 ==========
            List<Map<String, Object>> recentOrders = new ArrayList<>();
            List<Order> latestOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                    .orderByDesc(Order::getCreateTime)
                    .last("LIMIT 5")
            );
            
            String[] statusTextMap = {"待确认", "待支付", "已支付", "已发货", "已完成", "已取消", "已退款"};
            for (Order order : latestOrders) {
                Map<String, Object> item = new HashMap<>();
                item.put("orderNo", order.getOrderNo());
                // 获取用户名
                if (order.getUserId() != null) {
                    var user = userMapper.selectById(order.getUserId());
                    item.put("userName", user != null ? user.getNickname() : "用户" + order.getUserId());
                } else {
                    item.put("userName", "匿名用户");
                }
                item.put("amount", order.getActualAmount() != null ? order.getActualAmount() : order.getTotalAmount());
                int status = order.getOrderStatus() != null ? order.getOrderStatus() : 0;
                item.put("status", status < statusTextMap.length ? statusTextMap[status] : "未知");
                recentOrders.add(item);
            }
            data.put("recentOrders", recentOrders);
            
            result.put("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("message", "获取数据失败: " + e.getMessage());
        }
        
        return result;
    }
}
