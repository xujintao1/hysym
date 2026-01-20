package com.mallmember.vo;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.entity.GoodPrice;
import lombok.Data;

/**
 * 商户端喵街好价分页VO
 */
@Data
public class MerchantGoodPricePageVO {
    
    /**
     * 分页数据
     */
    private Page<GoodPrice> page;
    
    /**
     * 统计数据
     */
    private GoodPriceStats stats;
    
    /**
     * 统计数据内部类
     */
    @Data
    public static class GoodPriceStats {
        /**
         * 总数
         */
        private Long total;
        
        /**
         * 上架数量
         */
        private Long active;
        
        /**
         * 已售数量
         */
        private Long sold;
    }
}
