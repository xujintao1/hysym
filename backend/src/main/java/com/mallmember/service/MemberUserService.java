package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.MemberUser;
import com.mallmember.vo.UserAssetsVO;
import com.mallmember.vo.OrderStatusCountVO;

/**
 * 会员用户服务接口
 */
public interface MemberUserService extends IService<MemberUser> {
    
    /**
     * 获取会员统计数据
     */
    com.mallmember.vo.MemberStatisticsVO getStatistics();
    
    /**
     * 分页查询会员列表
     * @param userType 用户类型: normal-普通用户（shop_id为空）, merchant-商户用户（shop_id不为空）, 不传则查全部
     * @param hasCard 是否持有会员卡: 1-是, 0-否, null-全部
     */
    Page<MemberUser> getPageList(int current, int size, String nickname, String phone, Integer status, String userType, Integer hasCard);
    
    /**
     * 根据openid获取用户
     */
    MemberUser getByOpenid(String openid);
    
    /**
     * 更新用户积分
     */
    boolean updatePoints(Long userId, Integer points);
    
    /**
     * 更新用户余额
     */
    boolean updateBalance(Long userId, java.math.BigDecimal amount);
    
    /**
     * 获取用户资产汇总
     */
    UserAssetsVO getUserAssets(Long userId);
    
    /**
     * 获取订单状态统计
     */
    OrderStatusCountVO getOrderStatusCount(Long userId);
    
    /**
     * 获取会员消费统计
     */
    java.util.Map<String, Object> getMemberStatistics(Long userId);
    
    /**
     * 获取商户用户统计数据
     */
    java.util.Map<String, Object> getMerchantStatistics();
    
    /**
     * 更新会员信息并同步修改关联店铺状态
     * @param memberUser 会员信息
     * @return 是否成功
     */
    boolean updateMemberWithShop(MemberUser memberUser);
}
