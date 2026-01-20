package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.entity.MemberCard;
import com.mallmember.entity.MemberCardTransaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 会员卡服务接口
 */
public interface MemberCardService {

    /**
     * 开通会员卡
     * @param userId 用户ID
     * @return 会员卡信息
     */
    MemberCard openCard(Long userId);

    /**
     * 根据用户ID查询会员卡
     * @param userId 用户ID
     * @return 会员卡信息
     */
    MemberCard getCardByUserId(Long userId);

    /**
     * 检查用户是否已开通会员卡
     * @param userId 用户ID
     * @return true-已开通，false-未开通
     */
    boolean hasCard(Long userId);

    /**
     * 充值
     * @param userId 用户ID
     * @param amount 充值金额
     * @param transactionNo 交易流水号（微信支付返回）
     * @param remark 备注
     */
    void recharge(Long userId, BigDecimal amount, String transactionNo, String remark);

    /**
     * 消费（扣款）
     * @param userId 用户ID
     * @param amount 消费金额
     * @param orderId 订单ID
     * @param remark 备注
     * @return 交易流水号
     */
    String consume(Long userId, BigDecimal amount, Long orderId, String remark);

    /**
     * 退款
     * @param userId 用户ID
     * @param amount 退款金额
     * @param orderId 订单ID
     * @param remark 备注
     */
    void refund(Long userId, BigDecimal amount, Long orderId, String remark);

    /**
     * 查询余额
     * @param userId 用户ID
     * @return 余额
     */
    BigDecimal getBalance(Long userId);

    /**
     * 分页查询交易记录
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @return 交易记录分页
     */
    Page<MemberCardTransaction> getTransactions(Long userId, Integer page, Integer size, Integer transactionType);

    /**
     * 查询最近的交易记录
     * @param userId 用户ID
     * @param limit 数量
     * @return 交易记录列表
     */
    List<MemberCardTransaction> getRecentTransactions(Long userId, Integer limit);

    /**
     * 检查余额是否充足
     * @param userId 用户ID
     * @param amount 需要的金额
     * @return true-充足，false-不足
     */
    boolean checkBalance(Long userId, BigDecimal amount);

    /**
     * 获取会员卡统计信息
     * @param userId 用户ID
     * @return 统计信息
     */
    Map<String, Object> getStatistics(Long userId);
    
    /**
     * 管理端：查询所有交易记录（分页）
     * @param page 页码
     * @param size 每页数量
     * @param userId 用户ID（可选）
     * @param cardNo 会员卡号（可选）
     * @param transactionType 交易类型（可选）
     * @param paymentMethod 支付方式（可选）
     * @param remarkKeyword 备注关键词（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 交易记录分页
     */
    Page<MemberCardTransaction> getAdminTransactions(int page, int size, Long shopId, Long userId, String cardNo, 
        Integer transactionType, String paymentMethod, String remarkKeyword, String startTime, String endTime);
    
    /**
     * 管理端：查询所有充值记录（分页）
     * @param page 页码
     * @param size 每页数量
     * @param userId 用户ID（可选）
     * @param status 状态（可选）
     * @return 充值记录分页
     */
    Page<MemberCardTransaction> getAdminRechargeRecords(int page, int size, Long userId, Integer status);
    
    /**
     * 管理端：平台充值（赠送余额）
     * 用于中奖奖励、活动奖励等场景
     * @param userId 用户ID
     * @param amount 充值金额
     * @param type 充值类型（LOTTERY-抽奖奖励, ACTIVITY-活动奖励, COMPENSATION-补偿, OTHER-其他）
     * @param remark 备注
     * @param operatorId 操作员ID
     * @return 交易流水号
     */
    String platformRecharge(Long userId, BigDecimal amount, String type, String remark, Long operatorId);
    
    /**
     * 管理端：批量平台充值
     * @param userIds 用户ID列表
     * @param amount 每人充值金额
     * @param type 充值类型
     * @param remark 备注
     * @param operatorId 操作员ID
     * @return 成功充值数量
     */
    int batchPlatformRecharge(List<Long> userIds, BigDecimal amount, String type, String remark, Long operatorId);
    
    /**
     * 重新计算所有会员卡的累计充值和累计消费
     * 从交易记录中重新统计，修复历史数据问题
     * @return 统计结果
     */
    Map<String, Object> recalculateAllStatistics();
}
