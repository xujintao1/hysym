package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.ShoppingCart;
import com.mallmember.mapper.ShoppingCartMapper;
import com.mallmember.service.IShoppingCartService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 购物车服务实现类
 */
@Service
public class ShoppingCartServiceImpl extends ServiceImpl<ShoppingCartMapper, ShoppingCart> implements IShoppingCartService {

    @Override
    @Transactional
    public boolean addToCart(Long userId, Long productId, Integer quantity) {
        // 检查购物车中是否已存在该商品
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, userId)
               .eq(ShoppingCart::getProductId, productId);
        
        ShoppingCart existingCart = getOne(wrapper);
        
        if (existingCart != null) {
            // 如果已存在，增加数量
            existingCart.setQuantity(existingCart.getQuantity() + quantity);
            return updateById(existingCart);
        } else {
            // 不存在，新增
            ShoppingCart cart = new ShoppingCart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setQuantity(quantity);
            cart.setSelected(1); // 默认选中
            return save(cart);
        }
    }

    @Override
    public List<ShoppingCart> getCartList(Long userId) {
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, userId)
               .orderByDesc(ShoppingCart::getCreateTime);
        return list(wrapper);
    }

    @Override
    @Transactional
    public boolean updateQuantity(Long id, Integer quantity) {
        ShoppingCart cart = getById(id);
        if (cart != null) {
            cart.setQuantity(quantity);
            return updateById(cart);
        }
        return false;
    }

    @Override
    @Transactional
    public boolean removeItems(List<Long> ids) {
        return removeByIds(ids);
    }

    @Override
    @Transactional
    public boolean updateSelected(List<Long> ids, Integer selected) {
        for (Long id : ids) {
            ShoppingCart cart = getById(id);
            if (cart != null) {
                cart.setSelected(selected);
                updateById(cart);
            }
        }
        return true;
    }

    @Override
    @Transactional
    public boolean clearCart(Long userId) {
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, userId);
        return remove(wrapper);
    }

    @Override
    public int getCartCount(Long userId) {
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, userId);
        return (int) count(wrapper);
    }
}
