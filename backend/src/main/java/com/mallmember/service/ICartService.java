package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.vo.CartItemVO;
import com.mallmember.vo.CartStatisticsVO;

/**
 * 购物车管理服务接口
 */
public interface ICartService {
    
    /**
     * 获取购物车统计数据
     */
    CartStatisticsVO getStatistics();
    
    /**
     * 获取购物车列表(分页)
     */
    Page<CartItemVO> getCartList(Integer current, Integer size);
    
    /**
     * 删除购物车项
     */
    boolean deleteCartItem(Long id);
    
    /**
     * 清理过期数据
     * @param days 多少天以上未下单的数据
     * @return 清理数量
     */
    int clearExpiredData(Integer days);
}
