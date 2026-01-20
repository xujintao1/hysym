package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.entity.Product;
import com.mallmember.entity.ShoppingCart;
import com.mallmember.mapper.ProductMapper;
import com.mallmember.mapper.ShoppingCartMapper;
import com.mallmember.service.ICartService;
import com.mallmember.vo.CartItemVO;
import com.mallmember.vo.CartStatisticsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 购物车管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements ICartService {
    
    private final ShoppingCartMapper shoppingCartMapper;
    private final ProductMapper productMapper;
    
    @Override
    public CartStatisticsVO getStatistics() {
        CartStatisticsVO stats = new CartStatisticsVO();
        
        // 总购物车数（按用户分组计数）
        Long totalCarts = shoppingCartMapper.selectCount(null);
        stats.setTotalCarts(totalCarts);
        
        // 今日新增
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LambdaQueryWrapper<ShoppingCart> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(ShoppingCart::getCreateTime, startOfDay);
        Long todayAdd = shoppingCartMapper.selectCount(todayWrapper);
        stats.setTodayAdd(todayAdd);
        
        // 平均商品数
        List<ShoppingCart> allCarts = shoppingCartMapper.selectList(null);
        if (!allCarts.isEmpty()) {
            double avgItems = allCarts.stream()
                    .mapToInt(ShoppingCart::getQuantity)
                    .average()
                    .orElse(0.0);
            stats.setAvgItems(avgItems);
        } else {
            stats.setAvgItems(0.0);
        }
        
        // 转化率（暂时设置为0，需要订单数据计算）
        stats.setConversionRate(0.0);
        
        // 热门商品TOP10
        Map<Long, Long> productCountMap = allCarts.stream()
                .collect(Collectors.groupingBy(
                        ShoppingCart::getProductId,
                        Collectors.counting()
                ));
        
        List<CartStatisticsVO.TopProduct> topProducts = productCountMap.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(10)
                .map(entry -> {
                    CartStatisticsVO.TopProduct tp = new CartStatisticsVO.TopProduct();
                    Product product = productMapper.selectById(entry.getKey());
                    tp.setName(product != null ? product.getProductName() : "未知商品");
                    tp.setCount(entry.getValue());
                    return tp;
                })
                .collect(Collectors.toList());
        
        stats.setTopProducts(topProducts);
        
        return stats;
    }
    
    @Override
    public Page<CartItemVO> getCartList(Integer current, Integer size) {
        Page<ShoppingCart> page = new Page<>(current, size);
        Page<ShoppingCart> cartPage = shoppingCartMapper.selectPage(page, null);
        
        // 转换为VO
        Page<CartItemVO> voPage = new Page<>(cartPage.getCurrent(), cartPage.getSize(), cartPage.getTotal());
        List<CartItemVO> voList = cartPage.getRecords().stream().map(cart -> {
            CartItemVO vo = new CartItemVO();
            vo.setId(cart.getId());
            vo.setUserId(cart.getUserId());
            vo.setProductId(cart.getProductId());
            vo.setQuantity(cart.getQuantity());
            vo.setSelected(cart.getSelected());
            vo.setCreateTime(cart.getCreateTime());
            
            // 查询商品信息
            Product product = productMapper.selectById(cart.getProductId());
            if (product != null) {
                vo.setProductName(product.getProductName());
                vo.setPrice(product.getPrice());
            }
            
            return vo;
        }).collect(Collectors.toList());
        
        voPage.setRecords(voList);
        return voPage;
    }
    
    @Override
    public boolean deleteCartItem(Long id) {
        int result = shoppingCartMapper.deleteById(id);
        return result > 0;
    }
    
    @Override
    public int clearExpiredData(Integer days) {
        LocalDateTime expiredTime = DateTimeUtil.now().minusDays(days);
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(ShoppingCart::getCreateTime, expiredTime);
        
        int result = shoppingCartMapper.delete(wrapper);
        log.info("清理{}天以上的过期购物车数据，共清理{}条", days, result);
        return result;
    }
}
