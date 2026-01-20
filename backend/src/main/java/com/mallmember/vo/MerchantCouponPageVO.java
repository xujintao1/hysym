package com.mallmember.vo;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.entity.Coupon;
import lombok.Data;

/**
 * 商户优惠券分页VO
 * 包含分页数据和统计信息
 */
@Data
public class MerchantCouponPageVO {
    
    /**
     * 分页数据
     */
    private Page<Coupon> page;
    
    /**
     * 统计数据
     */
    private CouponStats stats;
    
    @Data
    public static class CouponStats {
        /**
         * 总数（符合筛选条件的优惠券总数）
         */
        private Long total;
        
        /**
         * 启用中的数量
         */
        private Long active;
        
        /**
         * 已领取总数
         */
        private Long received;
    }
}
