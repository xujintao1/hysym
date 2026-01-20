package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.dto.CashierDTO;
import com.mallmember.entity.Order;
import com.mallmember.entity.Shop;
import com.mallmember.vo.MerchantStatsVO;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 商户服务接口
 */
public interface MerchantService {
    
    /**
     * 判断用户是否是商户
     * @param userId 用户ID
     * @return true-是商户，false-不是商户
     */
    boolean isMerchantUser(Long userId);
    
    /**
     * 获取商户的店铺信息
     * @param userId 用户ID
     * @return 店铺信息
     */
    Shop getMerchantShop(Long userId);
    
    /**
     * 根据店铺ID获取店铺信息
     * @param shopId 店铺ID
     * @return 店铺信息
     */
    Shop getShopById(Long shopId);
    
    /**
     * 获取今日数据统计
     * @param shopId 店铺ID
     * @return 统计数据（订单数、销售额、待取货数等）
     */
    Map<String, Object> getTodayStats(Long shopId);
    
    /**
     * 核销取货码
     * @param pickupCode 取货码
     * @param shopId 店铺ID
     * @return 核销后的订单信息
     */
    Order verifyPickupCode(String pickupCode, Long shopId);
    
    /**
     * 获取商户订单列表
     * @param shopId 店铺ID
     * @param status 订单状态
     * @param orderSource 订单来源
     * @param orderNo 订单号搜索
     * @param page 页码
     * @param pageSize 每页大小
     * @return 订单分页列表
     */
    Page<Order> getMerchantOrders(Long shopId, Integer status, Integer orderSource, String orderNo, Integer page, Integer pageSize);
    
    /**
     * 创建店内订单（收银台）
     * @param dto 收银台DTO
     * @param shopId 店铺ID
     * @return 创建的订单
     */
    Order createInStoreOrder(CashierDTO dto, Long shopId);
    
    /**
     * 根据ID获取订单
     * @param orderId 订单ID
     * @return 订单信息
     */
    Order getOrderById(Long orderId);
    
    /**
     * 根据订单号和店铺ID获取订单
     * @param orderNo 订单号
     * @param shopId 店铺ID
     * @return 订单信息（如果订单不存在或不属于该店铺则返回null）
     */
    Order getOrderByNoAndShopId(String orderNo, Long shopId);
    
    /**
     * 订单发货
     * @param orderId 订单ID
     * @param deliveryType 配送方式：1-快递，2-自提
     * @param pickupCode 核销码（自提时必填）
     * @param logisticsCompany 物流公司（快递时选填）
     * @param trackingNumber 物流单号（快递时选填）
     * @param remark 备注（选填）
     */
    void deliverOrder(Long orderId, Integer deliveryType, String pickupCode, 
                     String logisticsCompany, String trackingNumber, String remark);
    
    /**
     * 完成订单
     * @param orderId 订单ID
     */
    void finishOrder(Long orderId);
    
    /**
     * 取消订单
     * @param orderId 订单ID
     * @param reason 取消原因
     */
    void cancelOrder(Long orderId, String reason);
    
    /**
     * 获取商户数据统计
     * @param shopId 店铺ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param period 时间周期
     * @return 统计数据
     */
    MerchantStatsVO getMerchantStats(Long shopId, String startDate, String endDate, String period);
    
    // ==================== 收银相关 ====================
    
    /**
     * 扫描顾客会员卡
     * @param code 会员卡号或二维码内容
     * @return 顾客信息（userId, nickname, balance, level等）
     */
    Map<String, Object> scanCustomerCard(String code);
    
    /**
     * 会员卡收款（扣减顾客余额）
     * @param customerId 顾客用户ID
     * @param amount 金额
     * @param shopId 店铺ID
     * @param shopName 店铺名称
     * @param remark 备注
     * @return 交易结果
     */
    Map<String, Object> cardPay(Long customerId, BigDecimal amount, Long shopId, String shopName, String remark);
    
    /**
     * 现金/微信收款（仅记录流水）
     * @param amount 金额
     * @param paymentMethod 支付方式（CASH/WECHAT）
     * @param shopId 店铺ID
     * @param shopName 店铺名称
     * @param remark 备注
     * @return 交易结果
     */
    Map<String, Object> cashPay(BigDecimal amount, String paymentMethod, Long shopId, String shopName, String remark);
    
    /**
     * 获取店铺收银记录
     * @param shopId 店铺ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param page 页码
     * @param pageSize 每页大小
     * @return 收银记录列表
     */
    Map<String, Object> getCashierRecords(Long shopId, String startDate, String endDate, Integer page, Integer pageSize);
    
    /**
     * 统计指定店铺和订单ID的订单数量（用于权限验证）
     * @param shopId 店铺ID
     * @param orderId 订单ID
     * @return 订单数量（0或1）
     */
    long countOrdersByShopAndOrderId(Long shopId, Long orderId);
}
