package com.mallmember.service;

import com.mallmember.dto.CreateOrderDTO;
import com.mallmember.entity.Order;
import com.mallmember.vo.OrderVO;

import java.util.List;

/**
 * 订单管理服务接口
 */
public interface IOrderManagementService {
    
    /**
     * 创建订单
     */
    OrderVO createOrder(CreateOrderDTO dto, Long userId);
    
    /**
     * 取消订单
     */
    boolean cancelOrder(Long orderId, Long userId, String reason);
    
    /**
     * 支付订单
     * @param orderId 订单ID
     * @param userId 用户ID
     * @param paymentType 支付方式
     * @param cardPayAmount 会员卡支付金额（为null或0表示不使用会员卡）
     * @return 支付是否成功
     */
    boolean payOrder(Long orderId, Long userId, Integer paymentType, java.math.BigDecimal cardPayAmount);
    
    /**
     * 确认收货
     */
    boolean confirmOrder(Long orderId, Long userId);
    
    /**
     * 订单发货
     */
    boolean deliverOrder(Long orderId, String logisticsCompany, String trackingNumber, String pickupCode, Integer deliveryType);
    
    /**
     * 获取订单详情（验证userId）
     */
    OrderVO getOrderDetail(Long orderId, Long userId);
    
    /**
     * 获取订单详情（管理后台用，不验证userId）
     */
    OrderVO getOrderDetailById(Long orderId);
    
    /**
     * 根据订单号获取订单详情（管理后台用）
     */
    OrderVO getOrderDetailByNo(String orderNo);
    
    /**
     * 根据支付订单号获取订单详情（微信订单中心跳转用）
     */
    OrderVO getOrderByPaymentNo(String paymentNo, Long userId);
    
    /**
     * 获取用户订单列表
     */
    List<OrderVO> getUserOrders(Long userId, List<Integer> statuses, Integer deliveryType);
    
    /**
     * 获取所有订单列表（管理后台用）
     */
    List<OrderVO> getAllOrders(Long shopId, String orderNo, Integer orderStatus, Integer payStatus);
    
    /**
     * 记录订单日志
     */
    void logOrder(Long orderId, Integer orderStatus, Long operatorId, Integer operatorType, String operation, String remark);
    
    /**
     * 批量删除订单（逻辑删除）
     */
    void batchDeleteOrders(List<Long> ids);
    
    /**
     * 通过核销码查询订单（商家扫码用）
     */
    OrderVO getOrderByPickupCode(String pickupCode);
}
