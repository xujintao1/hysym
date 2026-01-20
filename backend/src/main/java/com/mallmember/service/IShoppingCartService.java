package com.mallmember.service;

import com.mallmember.entity.ShoppingCart;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 购物车服务接口
 */
public interface IShoppingCartService extends IService<ShoppingCart> {
    
    /**
     * 添加商品到购物车
     * @param userId 用户ID
     * @param productId 商品ID
     * @param quantity 数量
     * @return 是否成功
     */
    boolean addToCart(Long userId, Long productId, Integer quantity);
    
    /**
     * 获取用户购物车列表
     * @param userId 用户ID
     * @return 购物车列表
     */
    List<ShoppingCart> getCartList(Long userId);
    
    /**
     * 更新购物车商品数量
     * @param id 购物车ID
     * @param quantity 新数量
     * @return 是否成功
     */
    boolean updateQuantity(Long id, Integer quantity);
    
    /**
     * 删除购物车商品
     * @param ids 购物车ID列表
     * @return 是否成功
     */
    boolean removeItems(List<Long> ids);
    
    /**
     * 更新选中状态
     * @param ids 购物车ID列表
     * @param selected 选中状态
     * @return 是否成功
     */
    boolean updateSelected(List<Long> ids, Integer selected);
    
    /**
     * 清空用户购物车
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean clearCart(Long userId);
    
    /**
     * 获取购物车商品数量
     * @param userId 用户ID
     * @return 商品数量
     */
    int getCartCount(Long userId);
}
