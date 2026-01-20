package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.dto.CancelOrderDTO;
import com.mallmember.dto.CreateOrderDTO;
import com.mallmember.context.UserContext;
import com.mallmember.entity.MemberCard;
import com.mallmember.entity.MemberCardTransaction;
import com.mallmember.entity.MemberUser;
import com.mallmember.entity.Order;
import com.mallmember.entity.Shop;
import com.mallmember.mapper.MemberCardMapper;
import com.mallmember.mapper.MemberCardTransactionMapper;
import com.mallmember.mapper.MemberUserMapper;
import com.mallmember.mapper.OrderMapper;
import com.mallmember.mapper.ShopMapper;
import com.mallmember.service.IOrderManagementService;
import com.mallmember.service.ShopService;
import com.mallmember.vo.OrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.util.StringUtils;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;

/**
 * 订单管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/order")
public class OrderManagementController {

    @Autowired
    private IOrderManagementService orderManagementService;
    
    @Autowired
    private ShopService shopService;
    
    @Autowired
    private MemberCardMapper memberCardMapper;
    
    @Autowired
    private MemberCardTransactionMapper memberCardTransactionMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private MemberUserMapper memberUserMapper;
    
    @Autowired
    private ShopMapper shopMapper;

    /**
     * 创建订单
     */
    @PostMapping("/create")
    public Result<OrderVO> createOrder(@RequestBody CreateOrderDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        
        // 详细日志：记录接收到的数据
        log.info("=== 创建订单请求 ===");
        log.info("userId: {}", userId);
        log.info("deliveryType: {}", dto.getDeliveryType());
        log.info("addressId: {}", dto.getAddressId());
        log.info("cartIds: {}", dto.getCartIds());
        log.info("items: {}", dto.getItems());
        
        log.info("couponId: {}", dto.getCouponId());
        log.info("buyerMessage: {}", dto.getBuyerMessage());
        
        // 验证地址：只有快递配送(1)需要地址，门店自提(2)不需要
        if (dto.getDeliveryType() == null) {
            dto.setDeliveryType(1); // 默认快递配送
        }
        if (dto.getDeliveryType() == 1 && dto.getAddressId() == null) {
            log.error("快递配送必须提供收货地址！");
            return Result.error("快递配送必须提供收货地址");
        }
        if (dto.getDeliveryType() == 2) {
            log.info("门店自提，无需收货地址");
        }
        
        try {
            OrderVO orderVO = orderManagementService.createOrder(dto, userId);
            log.info("订单创建成功: orderId={}", orderVO.getId());
            return Result.success(orderVO);
        } catch (Exception e) {
            log.error("创建订单失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 取消订单
     */
    @PutMapping("/{id}/cancel")
    public Result<String> cancelOrder(@PathVariable Long id, @RequestBody CancelOrderDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            orderManagementService.cancelOrder(id, userId, dto.getReason());
            return Result.success("取消成功");
        } catch (Exception e) {
            log.error("取消订单失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 确认收货
     */
    @PutMapping("/{id}/confirm")
    public Result<String> confirmOrder(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            orderManagementService.confirmOrder(id, userId);
            return Result.success("确认收货成功");
        } catch (Exception e) {
            log.error("确认收货失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 发货（管理后台用）
     */
    @PostMapping("/{id}/deliver")
    public Result<String> deliverOrder(@PathVariable Long id, @RequestBody java.util.Map<String, Object> params) {
        try {
            String logisticsCompany = (String) params.get("logisticsCompany");
            String trackingNumber = (String) params.get("trackingNumber");
            String pickupCode = (String) params.get("pickupCode");
            Integer deliveryType = params.get("deliveryType") != null ? 
                Integer.parseInt(params.get("deliveryType").toString()) : 1;
            
            log.info("订单发货：orderId={}, deliveryType={}, logisticsCompany={}, trackingNumber={}, pickupCode={}", 
                id, deliveryType, logisticsCompany, trackingNumber, pickupCode);
            
            // 调用service层的发货方法
            boolean success = orderManagementService.deliverOrder(id, logisticsCompany, trackingNumber, pickupCode, deliveryType);
            
            if (success) {
                return Result.success("发货成功");
            } else {
                return Result.error("发货失败");
            }
        } catch (Exception e) {
            log.error("订单发货失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取订单详情（包含订单项）- 管理后台用，不验证userId
     */
    @GetMapping("/{id}/detail")
    public Result<OrderVO> getOrderDetail(@PathVariable Long id) {
        try {
            // 管理后台查看订单详情，不需要验证userId
            OrderVO orderVO = orderManagementService.getOrderDetailById(id);
            return Result.success(orderVO);
        } catch (Exception e) {
            log.error("获取订单详情失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 根据订单号获取订单详情 - 管理后台用
     */
    @GetMapping("/by-no/{orderNo}/detail")
    public Result<OrderVO> getOrderDetailByNo(@PathVariable String orderNo) {
        try {
            log.info("根据订单号查询订单详情: orderNo={}", orderNo);
            OrderVO orderVO = orderManagementService.getOrderDetailByNo(orderNo);
            return Result.success(orderVO);
        } catch (Exception e) {
            log.error("获取订单详情失败: orderNo={}", orderNo, e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据支付订单号获取订单详情 - 微信订单中心跳转用
     */
    @GetMapping("/by-payment-no/{paymentNo}")
    public Result<OrderVO> getOrderByPaymentNo(@PathVariable String paymentNo, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            log.info("根据支付订单号查询订单: paymentNo={}, userId={}", paymentNo, userId);
            OrderVO orderVO = orderManagementService.getOrderByPaymentNo(paymentNo, userId);
            if (orderVO == null) {
                return Result.error("订单不存在");
            }
            return Result.success(orderVO);
        } catch (Exception e) {
            log.error("获取订单详情失败: paymentNo={}", paymentNo, e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户订单列表（当前用户）
     */
    @GetMapping("/my")
    public Result<List<OrderVO>> getUserOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer deliveryType,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            List<Integer> statuses = status != null ? 
                Arrays.asList(status.split(",")).stream().map(Integer::parseInt).toList() : null;
            
            List<OrderVO> orders = orderManagementService.getUserOrders(userId, statuses, deliveryType);
            return Result.success(orders);
        } catch (Exception e) {
            log.error("获取订单列表失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理后台获取所有订单列表（分页）
     */
    @GetMapping("/list")
    public Result<com.baomidou.mybatisplus.extension.plugins.pagination.Page<OrderVO>> getOrderList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long shopId,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer orderStatus,
            @RequestParam(required = false) Integer payStatus) {
        try {
            // 如果传入了userId，则按用户过滤；否则获取所有订单
            List<OrderVO> allOrders;
            if (userId != null) {
                log.info("按用户ID查询订单列表：userId={}", userId);
                allOrders = orderManagementService.getUserOrders(userId, 
                    orderStatus != null ? Arrays.asList(orderStatus) : null, null);
            } else {
                allOrders = orderManagementService.getAllOrders(shopId, orderNo, orderStatus, payStatus);
            }
            
            // 计算分页
            int start = (current - 1) * size;
            int end = Math.min(start + size, allOrders.size());
            List<OrderVO> pageOrders = start < allOrders.size() ? 
                allOrders.subList(start, end) : new java.util.ArrayList<>();
            
            // 构建分页结果
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<OrderVO> page = 
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(current, size, allOrders.size());
            page.setRecords(pageOrders);
            
            return Result.success(page);
        } catch (Exception e) {
            log.error("获取订单列表失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取订单统计数据（管理后台）
     */
    @GetMapping("/statistics")
    public Result<java.util.Map<String, Object>> getOrderStatistics() {
        try {
            List<OrderVO> allOrders = orderManagementService.getAllOrders(null, null, null, null);
            
            java.util.Map<String, Object> stats = new java.util.HashMap<>();
            stats.put("totalOrders", allOrders.size());
            stats.put("pendingPayOrders", allOrders.stream().filter(o -> o.getStatus() != null && o.getStatus() == 1).count());
            // 门店自提：待提货=status为2且有核销码
            stats.put("deliveredOrders", allOrders.stream().filter(o -> o.getStatus() != null && o.getStatus() == 2 && o.getPickupCode() != null && !o.getPickupCode().isEmpty()).count());
            stats.put("finishedOrders", allOrders.stream().filter(o -> o.getStatus() != null && o.getStatus() == 4).count());
            
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取订单统计失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取当前用户订单统计（小程序用）
     */
    @GetMapping("/my/statistics")
    public Result<java.util.Map<String, Object>> getMyOrderStatistics(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("用户未登录");
        }
        
        try {
            List<OrderVO> userOrders = orderManagementService.getUserOrders(userId, null, null);
            
            java.util.Map<String, Object> stats = new java.util.HashMap<>();
            stats.put("all", userOrders.size());
            // 待付款
            stats.put("pending", userOrders.stream().filter(o -> o.getStatus() != null && o.getStatus() == 1).count());
            // 待提货：已支付(status=2) + 配送方式为到店自提(deliveryType=2) + 有核销码 + 无退款
            stats.put("pickup", userOrders.stream().filter(o -> 
                o.getStatus() != null && o.getStatus() == 2 && 
                o.getPickupCode() != null && !o.getPickupCode().isEmpty() &&
                (o.getRefundStatus() == null || o.getRefundStatus() == 0)
            ).count());
            // 已完成
            stats.put("completed", userOrders.stream().filter(o -> o.getStatus() != null && o.getStatus() == 4).count());
            // 售后/退款（已取消+已退款）
            stats.put("refund", userOrders.stream().filter(o -> o.getStatus() != null && (o.getStatus() == 5 || o.getStatus() == 6)).count());
            
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取用户订单统计失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 批量删除订单（管理后台）
     */
    @DeleteMapping("/batch-delete")
    public Result<String> batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的订单");
        }
        
        try {
            log.info("批量删除订单，订单数量：{}", ids.size());
            orderManagementService.batchDeleteOrders(ids);
            return Result.success("批量删除成功");
        } catch (Exception e) {
            log.error("批量删除订单失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 支付订单（小程序用）- 支持会员卡余额支付
     */
    @PostMapping("/{id}/pay")
    public Result<java.util.Map<String, Object>> payOrder(
            @PathVariable Long id, 
            @RequestBody(required = false) java.util.Map<String, Object> params,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            // 获取订单信息
            OrderVO order = orderManagementService.getOrderDetail(id, userId);
            if (order == null) {
                return Result.error("订单不存在");
            }
            
            if (order.getStatus() != 1) {
                return Result.error("订单状态不正确，无法支付");
            }
            
            // 获取支付参数
            boolean useCardBalance = params != null && params.get("useCardBalance") != null 
                    ? (Boolean) params.get("useCardBalance") : false;
            BigDecimal cardPayAmount = params != null && params.get("cardPayAmount") != null
                    ? new BigDecimal(params.get("cardPayAmount").toString()) : BigDecimal.ZERO;
            BigDecimal wechatPayAmount = params != null && params.get("wechatPayAmount") != null
                    ? new BigDecimal(params.get("wechatPayAmount").toString()) : BigDecimal.ZERO;
            
            log.info("💳 支付参数 - 订单ID：{}，会员卡：{}，微信：{}", id, cardPayAmount, wechatPayAmount);
            
            // 1. 如果需要微信支付，调用微信支付接口（这里简化处理）
            if (wechatPayAmount.compareTo(BigDecimal.ZERO) > 0) {
                // TODO: 调用微信支付接口
                log.info("💰 微信支付金额：{}", wechatPayAmount);
            }
            
            // 2. 确定支付方式
            Integer paymentType;
            if (useCardBalance && wechatPayAmount.compareTo(BigDecimal.ZERO) == 0) {
                paymentType = 2;  // 余额支付
            } else if (!useCardBalance || cardPayAmount.compareTo(BigDecimal.ZERO) == 0) {
                paymentType = 1;  // 微信支付
            } else {
                paymentType = 3;  // 混合支付
            }
            
            // 3. ✅ 调用支付服务（会员卡扣款、更新订单状态、使用优惠券都在Service层统一事务处理）
            orderManagementService.payOrder(id, userId, paymentType, cardPayAmount);
            
            // 5. 获取更新后的订单（包含核销码）
            OrderVO updatedOrder = orderManagementService.getOrderDetail(id, userId);
            
            // 6. 返回支付结果
            java.util.Map<String, Object> paymentData = new java.util.HashMap<>();
            paymentData.put("orderId", id);
            paymentData.put("orderNo", order.getOrderNo());
            paymentData.put("totalAmount", order.getTotalAmount());
            paymentData.put("paymentMethod", paymentType);
            paymentData.put("paymentStatus", "success");
            paymentData.put("cardPayAmount", cardPayAmount);
            paymentData.put("wechatPayAmount", wechatPayAmount);
            
            // 如果是自提订单，返回核销码
            if (updatedOrder != null && updatedOrder.getDeliveryType() != null 
                && updatedOrder.getDeliveryType() == 2 && updatedOrder.getPickupCode() != null) {
                paymentData.put("pickupCode", updatedOrder.getPickupCode());
            }
            
            log.info("✅ 订单支付成功 - 订单号：{}，支付方式：{}，会员卡：{}，微信：{}", 
                     order.getOrderNo(), paymentType, cardPayAmount, wechatPayAmount);
            return Result.success(paymentData);
        } catch (Exception e) {
            log.error("订单支付失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 生成交易流水号
     */
    private String generateTransactionNo() {
        long timestamp = System.currentTimeMillis();
        String random = String.format("%04d", new Random().nextInt(10000));
        return "TXN" + timestamp + random;
    }

    /**
     * 查看物流信息（小程序用）
     */
    @GetMapping("/{id}/logistics")
    public Result<java.util.Map<String, Object>> getOrderLogistics(
            @PathVariable Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            OrderVO order = orderManagementService.getOrderDetail(id, userId);
            if (order == null) {
                return Result.error("订单不存在");
            }
            
            // 检查订单是否已发货
            if (order.getOrderStatus() < 3) {
                return Result.error("订单尚未发货");
            }
            
            // 检查是否有物流信息
            if (order.getLogisticsNo() == null || order.getLogisticsNo().isEmpty()) {
                return Result.error("暂无物流信息");
            }
            
            // 构建物流信息
            java.util.Map<String, Object> logistics = new java.util.HashMap<>();
            logistics.put("company", order.getLogisticsCompany() != null ? order.getLogisticsCompany() : "未知物流公司");
            logistics.put("number", order.getLogisticsNo());
            logistics.put("status", "运输中");
            
            // 物流轨迹（模拟数据，实际应该调用物流公司API）
            java.util.List<java.util.Map<String, String>> traces = new java.util.ArrayList<>();
            
            // 发货记录
            java.util.Map<String, String> trace1 = new java.util.HashMap<>();
            trace1.put("time", order.getDeliveryTime() != null ? 
                order.getDeliveryTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : 
                "2025-11-20 10:00:00");
            trace1.put("status", "【" + order.getLogisticsCompany() + "】您的快件已发出");
            traces.add(trace1);
            
            // 转运中心记录
            java.util.Map<String, String> trace2 = new java.util.HashMap<>();
            trace2.put("time", "2025-11-20 12:30:00");
            trace2.put("status", "【转运中心】快件已到达中转站");
            traces.add(trace2);
            
            // 派送中记录
            java.util.Map<String, String> trace3 = new java.util.HashMap<>();
            trace3.put("time", "2025-11-20 15:00:00");
            trace3.put("status", "【派送中】快件正在派送途中，请您准备签收");
            traces.add(trace3);
            
            logistics.put("traces", traces);
            
            log.info("查看物流：orderId={}, userId={}, logisticsNo={}", id, userId, order.getLogisticsNo());
            return Result.success(logistics);
        } catch (Exception e) {
            log.error("获取物流信息失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查看物流信息（管理后台用 - 不验证userId）
     */
    @GetMapping("/{id}/admin/logistics")
    public Result<java.util.Map<String, Object>> getAdminOrderLogistics(@PathVariable Long id) {
        try {
            OrderVO order = orderManagementService.getOrderDetailById(id);
            if (order == null) {
                return Result.error("订单不存在");
            }
            
            // 检查订单是否已发货
            if (order.getOrderStatus() == null || order.getOrderStatus() < 3) {
                return Result.error("订单尚未发货");
            }
            
            // 检查是否有物流信息
            if (order.getLogisticsNo() == null || order.getLogisticsNo().isEmpty()) {
                return Result.error("暂无物流信息");
            }
            
            // 构建物流信息
            java.util.Map<String, Object> logistics = new java.util.HashMap<>();
            logistics.put("company", order.getLogisticsCompany() != null ? order.getLogisticsCompany() : "未知物流公司");
            logistics.put("number", order.getLogisticsNo());
            logistics.put("status", "运输中");
            
            // 物流轨迹
            java.util.List<java.util.Map<String, String>> traces = new java.util.ArrayList<>();
            
            java.util.Map<String, String> trace1 = new java.util.HashMap<>();
            trace1.put("time", order.getDeliveryTime() != null ? 
                order.getDeliveryTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : 
                "2025-11-20 10:00:00");
            trace1.put("status", "【" + (order.getLogisticsCompany() != null ? order.getLogisticsCompany() : "物流公司") + "】您的快件已发出");
            traces.add(trace1);
            
            java.util.Map<String, String> trace2 = new java.util.HashMap<>();
            trace2.put("time", "2025-11-20 12:30:00");
            trace2.put("status", "【转运中心】快件已到达中转站");
            traces.add(trace2);
            
            java.util.Map<String, String> trace3 = new java.util.HashMap<>();
            trace3.put("time", "2025-11-20 15:00:00");
            trace3.put("status", "【派送中】快件正在派送途中，请您准备签收");
            traces.add(trace3);
            
            logistics.put("traces", traces);
            
            log.info("管理后台查看物流：orderId={}, logisticsNo={}", id, order.getLogisticsNo());
            return Result.success(logistics);
        } catch (Exception e) {
            log.error("获取物流信息失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取核销码（小程序和管理后台通用）
     */
    @GetMapping("/{id}/pickup-code")
    public Result<java.util.Map<String, Object>> getPickupCode(
            @PathVariable Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            // 使用getOrderDetailById，不验证userId（管理后台和用户都能查看）
            OrderVO order = orderManagementService.getOrderDetailById(id);
            if (order == null) {
                return Result.error("订单不存在");
            }
            
            // 检查是否为自提订单
            if (order.getDeliveryType() == null || order.getDeliveryType() != 2) {
                return Result.error("该订单不是自提订单");
            }
            
            // 检查核销码是否已生成
            if (order.getPickupCode() == null || order.getPickupCode().isEmpty()) {
                return Result.error("商家还未发货，请耐心等待");
            }
            
            // 门店自提订单：status=2（待提货）且有pickupCode即可查看
            // 快递配送订单：status=3（已发货）才能查看物流
            if (order.getOrderStatus() == null || order.getOrderStatus() < 2) {
                return Result.error("订单尚未支付或已取消");
            }
            
            // 返回真实的提货码数据
            java.util.Map<String, Object> pickupData = new java.util.HashMap<>();
            pickupData.put("pickupCode", order.getPickupCode());
            pickupData.put("orderNo", order.getOrderNo());
            
            // 添加订单金额信息
            pickupData.put("payAmount", order.getPayAmount());
            pickupData.put("actualAmount", order.getActualAmount());
            pickupData.put("totalAmount", order.getTotalAmount());
            
            // 从订单中获取店铺名称，如果有shopId则查询店铺详细信息
            String shopName = order.getShopName() != null ? order.getShopName() : "商贸城旗舰店";
            String shopAddress = "暂无店铺地址";
            String shopPhone = "暂无联系电话";
            String shopFloor = "";      // 楼层，例如：2F
            String shopLocation = "";   // 具体位置，例如：2F-11-123
            
            if (order.getShopId() != null) {
                try {
                    Shop shop = shopService.getById(order.getShopId());
                    if (shop != null) {
                        shopName = shop.getShopName();
                        shopAddress = shop.getAddress() != null ? shop.getAddress() : shopAddress;
                        shopPhone = shop.getContactPhone() != null ? shop.getContactPhone() : shopPhone;
                        shopFloor = shop.getFloor() != null ? shop.getFloor() : shopFloor;
                        shopLocation = shop.getLocation() != null ? shop.getLocation() : shopLocation;
                    }
                } catch (Exception e) {
                    log.warn("查询店铺信息失败: shopId={}", order.getShopId(), e);
                }
            }
            
            pickupData.put("shopName", shopName);
            pickupData.put("shopAddress", shopAddress);
            pickupData.put("shopPhone", shopPhone);
            pickupData.put("shopFloor", shopFloor);
            pickupData.put("shopLocation", shopLocation);
            
            // 计算有效期
            String validUntil = "2025-12-31 23:59:59";
            if (order.getPickupExpireTime() != null) {
                validUntil = order.getPickupExpireTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            } else if (order.getDeliveryTime() != null) {
                validUntil = order.getDeliveryTime().plusDays(7)
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            }
            pickupData.put("validUntil", validUntil);
            
            log.info("获取提货码：orderId={}, userId={}, pickupCode={}", id, userId, order.getPickupCode());
            return Result.success(pickupData);
        } catch (Exception e) {
            log.error("获取提货码失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 确认提货（小程序用）
     */
    @PostMapping("/{id}/confirm-pickup")
    public Result<String> confirmPickup(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, String> params,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String code = params.get("code");
        
        try {
            OrderVO order = orderManagementService.getOrderDetail(id, userId);
            if (order == null) {
                return Result.error("订单不存在");
            }
            
            if (order.getStatus() != 3) {
                return Result.error("订单状态不正确，无法提货");
            }
            
            // 验证提货码（实际应该从数据库验证）
            String expectedCode = "TH" + String.format("%06d", id);
            if (code != null && !code.equals(expectedCode)) {
                return Result.error("提货码不正确");
            }
            
            // 确认提货，更新订单状态为已完成
            orderManagementService.confirmOrder(id, userId);
            
            log.info("确认提货：orderId={}, userId={}, code={}", id, userId, code);
            return Result.success("提货成功");
        } catch (Exception e) {
            log.error("确认提货失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 商家扫码确认提货（后台管理系统用）
     */
    @PostMapping("/merchant/scan-confirm")
    public Result<OrderVO> merchantScanConfirmPickup(@RequestBody java.util.Map<String, String> params) {
        String pickupCode = params.get("pickupCode");
        
        if (pickupCode == null || pickupCode.trim().isEmpty()) {
            return Result.error("提货码不能为空");
        }
        
        try {
            // 通过提货码查找订单
            OrderVO order = orderManagementService.getOrderByPickupCode(pickupCode.trim());
            
            if (order == null) {
                log.warn("提货码无效：pickupCode={}", pickupCode);
                return Result.error("提货码无效或不存在");
            }
            
            // 验证订单状态（门店自提：status=2 已支付，快递配送：status=3 已发货）
            if (order.getStatus() != 2 && order.getStatus() != 3) {
                String statusText = getStatusText(order.getStatus());
                log.warn("订单状态不允许提货：orderId={}, status={}", order.getId(), statusText);
                return Result.error("订单状态不允许提货，当前状态：" + statusText);
            }
            
            // 检查是否有提货码
            if (order.getPickupCode() == null || order.getPickupCode().trim().isEmpty()) {
                log.warn("订单未生成提货码：orderId={}", order.getId());
                return Result.error("订单未生成提货码，请联系商家");
            }
            
            // 确认提货，更新订单状态为已完成（status=4）
            orderManagementService.confirmOrder(order.getId(), order.getUserId());
            
            // 返回更新后的订单信息
            OrderVO updatedOrder = orderManagementService.getOrderDetail(order.getId(), order.getUserId());
            
            log.info("商家扫码确认提货成功：orderId={}, pickupCode={}, orderNo={}", 
                    order.getId(), pickupCode, order.getOrderNo());
            
            return Result.success("提货确认成功", updatedOrder);
        } catch (Exception e) {
            log.error("商家扫码确认提货失败：pickupCode={}", pickupCode, e);
            return Result.error(e.getMessage() != null ? e.getMessage() : "确认提货失败");
        }
    }
    
    /**
     * 查询提货订单信息（不执行确认操作）- POST方式支持小程序
     */
    @PostMapping("/merchant/query-pickup")
    public Result<OrderVO> queryPickupOrder(@RequestBody java.util.Map<String, String> params) {
        String pickupCode = params.get("pickupCode");
        log.info("商家查询提货订单：pickupCode={}", pickupCode);
        
        if (pickupCode == null || pickupCode.trim().isEmpty()) {
            return Result.error("提货码不能为空");
        }
        
        try {
            // 通过Service查询订单
            OrderVO orderVO = orderManagementService.getOrderByPickupCode(pickupCode.trim());
            
            if (orderVO == null) {
                log.warn("提货码无效：pickupCode={}", pickupCode);
                return Result.error("提货码无效或不存在");
            }
            
            log.info("查询提货订单成功：orderNo={}, status={}", orderVO.getOrderNo(), orderVO.getStatus());
            
            return Result.success(orderVO);
        } catch (Exception e) {
            log.error("查询提货订单失败：pickupCode={}", pickupCode, e);
            return Result.error(e.getMessage() != null ? e.getMessage() : "查询订单失败");
        }
    }
    
    /**
     * 获取商家核销历史记录（按店铺筛选）
     */
    @GetMapping("/merchant/pickup-history")
    public Result<?> getPickupHistory(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        
        // 获取当前登录商户的店铺ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        // 获取商户绑定的店铺ID
        MemberUser memberUser = memberUserMapper.selectById(userId);
        Long shopId = memberUser != null ? memberUser.getShopId() : null;
        
        log.info("查询核销历史记录: userId={}, shopId={}, page={}, pageSize={}", userId, shopId, page, pageSize);
        
        if (shopId == null) {
            return Result.error("您不是商户，无法查看核销记录");
        }
        
        try {
            // 查询该店铺已完成的自提订单
            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Order::getShopId, shopId)  // ⭐ 按店铺筛选
                   .eq(Order::getDeliveryType, 2)  // 自提订单
                   .eq(Order::getOrderStatus, 4)   // 已完成
                   .isNotNull(Order::getPickupCode) // 有核销码
                   .orderByDesc(Order::getConfirmTime); // 按核销时间倒序
            
            // 分页查询
            Page<Order> pageParam = new Page<>(page, pageSize);
            Page<Order> orderPage = orderMapper.selectPage(pageParam, wrapper);
            
            // 转换为VO，并补充用户信息
            java.util.List<Map<String, Object>> records = new java.util.ArrayList<>();
            for (Order order : orderPage.getRecords()) {
                Map<String, Object> record = new HashMap<>();
                record.put("id", order.getId());
                record.put("orderNo", order.getOrderNo());
                record.put("pickupCode", order.getPickupCode());
                record.put("actualAmount", order.getPayAmount());
                record.put("confirmTime", order.getConfirmTime());
                record.put("receiverName", order.getReceiverName());
                
                // 获取用户信息
                if (order.getUserId() != null) {
                    MemberUser user = memberUserMapper.selectById(order.getUserId());
                    if (user != null) {
                        record.put("userName", user.getNickname() != null ? user.getNickname() : "会员");
                        record.put("userPhone", user.getPhone());
                    }
                }
                
                records.add(record);
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("records", records);
            result.put("total", orderPage.getTotal());
            result.put("page", orderPage.getCurrent());
            result.put("size", orderPage.getSize());
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询核销历史记录失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 商家订单列表查询（用于财务管理-线上订单收入页面）
     */
    @GetMapping("/merchant/list")
    public Result<?> getMerchantOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long shopId,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer payStatus,
            @RequestParam(required = false) Integer paymentType,
            @RequestParam(required = false) Integer orderStatus,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        log.info("查询商家订单列表: page={}, size={}, shopId={}, orderNo={}, userId={}, payStatus={}, paymentType={}, orderStatus={}", 
                page, size, shopId, orderNo, userId, payStatus, paymentType, orderStatus);
        
        try {
            // 构建查询条件
            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            
            // 新增：店铺筛选
            if (shopId != null) {
                wrapper.eq(Order::getShopId, shopId);
            }
            if (StringUtils.hasText(orderNo)) {
                wrapper.like(Order::getOrderNo, orderNo);
            }
            if (userId != null) {
                wrapper.eq(Order::getUserId, userId);
            }
            if (payStatus != null) {
                wrapper.eq(Order::getPayStatus, payStatus);
            }
            // 支付方式筛选
            if (paymentType != null) {
                wrapper.eq(Order::getPaymentType, paymentType);
            }
            // 订单状态筛选
            if (orderStatus != null) {
                wrapper.eq(Order::getOrderStatus, orderStatus);
            }
            // 日期范围筛选
            if (StringUtils.hasText(startDate)) {
                wrapper.ge(Order::getPayTime, startDate + " 00:00:00");
            }
            if (StringUtils.hasText(endDate)) {
                wrapper.le(Order::getPayTime, endDate + " 23:59:59");
            }
            
            wrapper.orderByDesc(Order::getCreateTime);
            
            // 分页查询
            Page<Order> pageParam = new Page<>(page, size);
            Page<Order> orderPage = orderMapper.selectPage(pageParam, wrapper);
            
            // 预加载所有店铺信息（包括已删除的店铺，用于历史订单关联）
            Map<Long, Shop> shopCache = new HashMap<>();
            try {
                List<Shop> allShops = shopMapper.selectAllIncludeDeleted();
                for (Shop shop : allShops) {
                    shopCache.put(shop.getId(), shop);
                }
            } catch (Exception e) {
                log.warn("预加载店铺信息失败", e);
            }
            
            // 构建返回数据，添加店铺名称和位置
            List<Map<String, Object>> records = new ArrayList<>();
            for (Order order : orderPage.getRecords()) {
                Map<String, Object> orderMap = new HashMap<>();
                orderMap.put("id", order.getId());
                orderMap.put("orderNo", order.getOrderNo());
                orderMap.put("userId", order.getUserId());
                orderMap.put("shopId", order.getShopId());
                orderMap.put("totalAmount", order.getTotalAmount());
                orderMap.put("actualAmount", order.getActualAmount());
                orderMap.put("payAmount", order.getActualAmount());
                orderMap.put("paymentType", order.getPaymentType());
                orderMap.put("payStatus", order.getPayStatus());
                orderMap.put("orderStatus", order.getOrderStatus());
                orderMap.put("deliveryType", order.getDeliveryType());
                orderMap.put("payTime", order.getPayTime());
                orderMap.put("createTime", order.getCreateTime());
                orderMap.put("remark", order.getRemark());
                orderMap.put("discountAmount", order.getDiscountAmount());
                orderMap.put("receiverName", order.getReceiverName());
                orderMap.put("receiverPhone", order.getReceiverPhone());
                orderMap.put("receiverAddress", order.getReceiverAddress());
                orderMap.put("finishTime", order.getFinishTime());
                
                // 获取店铺名称和位置
                if (order.getShopId() != null && order.getShopId() > 0) {
                    Shop shop = shopCache.get(order.getShopId());
                    if (shop != null) {
                        orderMap.put("shopName", shop.getShopName());
                        orderMap.put("shopLocation", shop.getLocation());  // 店铺区域
                        orderMap.put("shopAddress", shop.getAddress());    // 店铺地址
                        orderMap.put("floor", shop.getFloor());            // 楼层
                    } else {
                        orderMap.put("shopName", "店铺" + order.getShopId());
                        orderMap.put("shopLocation", "-");
                        orderMap.put("shopAddress", "-");
                        orderMap.put("floor", "-");
                    }
                } else {
                    orderMap.put("shopName", "未分配店铺");
                    orderMap.put("shopLocation", "-");
                    orderMap.put("shopAddress", "-");
                    orderMap.put("floor", "-");
                }
                
                records.add(orderMap);
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("records", records);
            result.put("total", orderPage.getTotal());
            result.put("page", orderPage.getCurrent());
            result.put("size", orderPage.getSize());
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询商家订单列表失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 商家订单统计（用于财务管理-线上订单收入页面）
     */
    @GetMapping("/merchant/statistics")
    public Result<?> getMerchantOrderStatistics(@RequestParam(required = false) Integer payStatus) {
        log.info("查询商家订单统计: payStatus={}", payStatus);
        
        try {
            Map<String, Object> statistics = new HashMap<>();
            
            // 获取今日开始和结束时间
            java.time.LocalDateTime todayStart = java.time.LocalDate.now().atStartOfDay();
            java.time.LocalDateTime todayEnd = java.time.LocalDate.now().atTime(23, 59, 59);
            
            // 获取本月开始和结束时间
            java.time.LocalDateTime monthStart = java.time.LocalDate.now().withDayOfMonth(1).atStartOfDay();
            java.time.LocalDateTime monthEnd = java.time.LocalDate.now().atTime(23, 59, 59);
            
            // ✅ 今日订单统计（排除已取消和已退款的订单）
            LambdaQueryWrapper<Order> todayWrapper = new LambdaQueryWrapper<>();
            if (payStatus != null) {
                todayWrapper.eq(Order::getPayStatus, payStatus);
            }
            // ✅ 关键：排除已取消(5)和已退款(6)的订单
            todayWrapper.notIn(Order::getOrderStatus, 5, 6);
            todayWrapper.ge(Order::getCreateTime, todayStart)
                       .le(Order::getCreateTime, todayEnd);
            
            List<Order> todayOrders = orderMapper.selectList(todayWrapper);
            BigDecimal todayAmount = todayOrders.stream()
                    .map(Order::getActualAmount)  // ✅ 使用实付金额
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            // ✅ 本月订单统计（排除已取消和已退款的订单）
            LambdaQueryWrapper<Order> monthWrapper = new LambdaQueryWrapper<>();
            if (payStatus != null) {
                monthWrapper.eq(Order::getPayStatus, payStatus);
            }
            // ✅ 关键：排除已取消(5)和已退款(6)的订单
            monthWrapper.notIn(Order::getOrderStatus, 5, 6);
            monthWrapper.ge(Order::getCreateTime, monthStart)
                       .le(Order::getCreateTime, monthEnd);
            
            List<Order> monthOrders = orderMapper.selectList(monthWrapper);
            BigDecimal monthAmount = monthOrders.stream()
                    .map(Order::getActualAmount)  // ✅ 使用实付金额
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            // ✅ 总订单统计（排除已取消和已退款的订单）
            LambdaQueryWrapper<Order> totalWrapper = new LambdaQueryWrapper<>();
            if (payStatus != null) {
                totalWrapper.eq(Order::getPayStatus, payStatus);
            }
            // ✅ 关键：排除已取消(5)和已退款(6)的订单
            totalWrapper.notIn(Order::getOrderStatus, 5, 6);
            
            List<Order> allOrders = orderMapper.selectList(totalWrapper);
            BigDecimal totalAmount = allOrders.stream()
                    .map(Order::getActualAmount)  // ✅ 使用实付金额
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            statistics.put("todayAmount", todayAmount);
            statistics.put("todayCount", todayOrders.size());
            statistics.put("monthAmount", monthAmount);
            statistics.put("monthCount", monthOrders.size());
            statistics.put("totalAmount", totalAmount);
            statistics.put("totalOrders", allOrders.size());
            
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("查询商家订单统计失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取订单状态文本
     */
    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 1: return "待支付";
            case 2: return "已支付";
            case 3: return "待取货";
            case 4: return "已完成";
            case 5: return "已取消";
            default: return "未知";
        }
    }
    
    /**
     * 将Order实体转换为OrderVO
     */
    private OrderVO convertToVO(Order order) {
        if (order == null) {
            return null;
        }
        
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setUserId(order.getUserId());
        vo.setShopId(order.getShopId());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setActualAmount(order.getActualAmount());
        vo.setDiscountAmount(order.getDiscountAmount());
        vo.setDeliveryType(order.getDeliveryType());
        vo.setOrderStatus(order.getOrderStatus());
        vo.setPayStatus(order.getPayStatus());
        vo.setPaymentType(order.getPaymentType());
        vo.setPickupCode(order.getPickupCode());
        vo.setLogisticsCompany(order.getLogisticsCompany());
        vo.setLogisticsNo(order.getLogisticsNo());
        vo.setCreateTime(order.getCreateTime());
        vo.setPayTime(order.getPayTime());
        vo.setDeliveryTime(order.getDeliveryTime());
        vo.setConfirmTime(order.getConfirmTime());
        vo.setCancelTime(order.getCancelTime());
        vo.setCancelReason(order.getCancelReason());
        vo.setBuyerMessage(order.getBuyerMessage());
        
        // 设置订单状态（兼容前端）
        vo.setStatus(order.getOrderStatus());
        
        return vo;
    }
}
