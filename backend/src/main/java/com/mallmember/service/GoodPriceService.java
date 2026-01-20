package com.mallmember.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.GoodPrice;
import com.mallmember.entity.Product;
import com.mallmember.entity.Shop;
import com.mallmember.mapper.GoodPriceMapper;
import com.mallmember.mapper.ProductMapper;
import com.mallmember.mapper.ShopMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;

/**
 * 喵街好价服务类
 */
@Service
public class GoodPriceService extends ServiceImpl<GoodPriceMapper, GoodPrice> {

    @Autowired
    private ShopMapper shopMapper;

    @Autowired
    private ProductMapper productMapper;

    /**
     * 分页查询喵街好价商品
     */
    public Page<GoodPrice> getGoodPricePage(int current, int size, GoodPrice query) {
        Page<GoodPrice> page = new Page<>(current, size);
        LambdaQueryWrapper<GoodPrice> wrapper = new LambdaQueryWrapper<>();
        
        // 排除已删除的商品（解除商户身份时会软删除商品）
        wrapper.and(w -> w.isNull(GoodPrice::getDeleted).or().eq(GoodPrice::getDeleted, 0));
        
        // 商品名称模糊查询
        if (query.getProductName() != null && !query.getProductName().isEmpty()) {
            wrapper.like(GoodPrice::getProductName, query.getProductName());
        }
        
        // 促销类型查询
        if (query.getPromotionType() != null && !query.getPromotionType().isEmpty()) {
            wrapper.eq(GoodPrice::getPromotionType, query.getPromotionType());
        }
        
        // 状态查询
        if (query.getStatus() != null) {
            wrapper.eq(GoodPrice::getStatus, query.getStatus());
        }
        
        // 推荐查询
        if (query.getIsRecommend() != null) {
            wrapper.eq(GoodPrice::getIsRecommend, query.getIsRecommend());
        }
        
        // 热卖查询
        if (query.getIsHot() != null) {
            wrapper.eq(GoodPrice::getIsHot, query.getIsHot());
        }
        
        // 新品查询
        if (query.getIsNew() != null) {
            wrapper.eq(GoodPrice::getIsNew, query.getIsNew());
        }
        
        // 按排序和ID排序
        wrapper.orderByAsc(GoodPrice::getSortOrder, GoodPrice::getId);
        
        Page<GoodPrice> result = page(page, wrapper);
        
        // 填充店铺名称和位置
        fillShopInfo(result.getRecords());
        
        return result;
    }

    /**
     * 获取上架的喵街好价商品（小程序端使用）
     */
    public Page<GoodPrice> getActiveGoodPricePage(int current, int size) {
        Page<GoodPrice> page = new Page<>(current, size);
        LambdaQueryWrapper<GoodPrice> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询上架的商品
        wrapper.eq(GoodPrice::getStatus, 1);
        
        // 查询活动时间内的商品
        LocalDateTime now = DateTimeUtil.now();
        wrapper.le(GoodPrice::getStartTime, now);
        wrapper.ge(GoodPrice::getEndTime, now);
        
        // 按排序排序
        wrapper.orderByAsc(GoodPrice::getSortOrder);
        
        Page<GoodPrice> result = page(page, wrapper);
        
        // 填充店铺名称
        fillShopName(result.getRecords());
        
        return result;
    }

    /**
     * 填充商品列表的店铺名称
     * 如果good_price表没有shopId，则从product表获取
     */
    private void fillShopName(java.util.List<GoodPrice> goodPriceList) {
        if (goodPriceList == null || goodPriceList.isEmpty()) {
            return;
        }
        
        for (GoodPrice goodPrice : goodPriceList) {
            Long shopId = goodPrice.getShopId();
            
            // 如果good_price表没有shopId，从product表获取
            if (shopId == null && goodPrice.getProductId() != null) {
                Product product = productMapper.selectById(goodPrice.getProductId());
                if (product != null && product.getShopId() != null) {
                    shopId = product.getShopId();
                    goodPrice.setShopId(shopId); // 同时设置shopId，方便后续使用
                }
            }
            
            // 根据shopId获取店铺名称
            if (shopId != null) {
                Shop shop = shopMapper.selectById(shopId);
                if (shop != null) {
                    goodPrice.setShopName(shop.getShopName());
                }
            }
        }
    }
    
    /**
     * 填充商品列表的店铺信息（名称和位置）
     * 如果good_price表没有shopId，则从product表获取
     */
    private void fillShopInfo(java.util.List<GoodPrice> goodPriceList) {
        if (goodPriceList == null || goodPriceList.isEmpty()) {
            return;
        }
        
        for (GoodPrice goodPrice : goodPriceList) {
            Long shopId = goodPrice.getShopId();
            
            // 如果good_price表没有shopId，从product表获取
            if (shopId == null && goodPrice.getProductId() != null) {
                Product product = productMapper.selectById(goodPrice.getProductId());
                if (product != null && product.getShopId() != null) {
                    shopId = product.getShopId();
                    goodPrice.setShopId(shopId); // 同时设置shopId，方便后续使用
                }
            }
            
            // 根据shopId获取店铺名称和位置（包括已删除的店铺）
            if (shopId != null) {
                Shop shop = shopMapper.selectByIdIncludeDeleted(shopId);
                if (shop != null) {
                    goodPrice.setShopName(shop.getShopName());
                    goodPrice.setShopLocation(shop.getLocation());
                    goodPrice.setShopAddress(shop.getAddress());
                }
            }
        }
    }

    /**
     * 保存或更新商品（自动计算折扣率）
     */
    public boolean saveOrUpdateGoodPrice(GoodPrice goodPrice) {
        // 自动计算折扣率
        if (goodPrice.getOriginalPrice() != null && goodPrice.getCurrentPrice() != null
                && goodPrice.getOriginalPrice().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal discountRate = goodPrice.getCurrentPrice()
                    .divide(goodPrice.getOriginalPrice(), 2, RoundingMode.HALF_UP);
            goodPrice.setDiscountRate(discountRate);
        }
        
        return saveOrUpdate(goodPrice);
    }

    /**
     * 批量上架
     */
    public boolean batchOnline(java.util.List<Long> ids) {
        return lambdaUpdate()
                .in(GoodPrice::getId, ids)
                .set(GoodPrice::getStatus, 1)
                .update();
    }

    /**
     * 批量下架
     */
    public boolean batchOffline(java.util.List<Long> ids) {
        return lambdaUpdate()
                .in(GoodPrice::getId, ids)
                .set(GoodPrice::getStatus, 0)
                .update();
    }

    /**
     * 上架/下架切换
     */
    public boolean toggleStatus(Long id) {
        GoodPrice goodPrice = getById(id);
        if (goodPrice == null) {
            return false;
        }
        goodPrice.setStatus(goodPrice.getStatus() == 1 ? 0 : 1);
        return updateById(goodPrice);
    }

    /**
     * 同步商品信息到喵街好价
     * 当Product更新时调用此方法，同步更新所有关联的good_price记录
     * @param productId 商品ID
     */
    public void syncProductInfo(Long productId) {
        if (productId == null) {
            return;
        }
        
        // 查询商品信息
        Product product = productMapper.selectById(productId);
        if (product == null) {
            return;
        }
        
        // 查询所有关联的喵街好价记录
        LambdaQueryWrapper<GoodPrice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GoodPrice::getProductId, productId);
        java.util.List<GoodPrice> goodPriceList = list(wrapper);
        
        if (goodPriceList.isEmpty()) {
            return;
        }
        
        // 批量更新商品信息
        for (GoodPrice goodPrice : goodPriceList) {
            goodPrice.setProductName(product.getProductName());
            goodPrice.setProductImage(product.getMainImage());
            goodPrice.setShopId(product.getShopId());
            
            // 只有当商品原价改变时，才更新originalPrice
            if (product.getPrice() != null) {
                goodPrice.setOriginalPrice(product.getPrice());
                
                // 重新计算折扣率
                if (goodPrice.getCurrentPrice() != null && product.getPrice().compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal discountRate = goodPrice.getCurrentPrice()
                            .divide(product.getPrice(), 2, RoundingMode.HALF_UP);
                    goodPrice.setDiscountRate(discountRate);
                }
            }
            
            // 同步库存（如果商品库存减少，good_price库存也应相应减少）
            if (product.getStock() != null && goodPrice.getStock() != null) {
                if (product.getStock() < goodPrice.getStock()) {
                    goodPrice.setStock(product.getStock());
                }
            }
            
            // 【重要】同步审核状态和上架状态（完全同步）
            // auditStatus: 0-待审核, 1-已通过, 2-已拒绝
            if (product.getAuditStatus() != null && product.getAuditStatus() == 1 
                && product.getStatus() != null && product.getStatus() == 1) {
                // 商品审核通过且已上架 → 自动上架喵街好价
                goodPrice.setStatus(1);
            } else {
                // 其他情况（待审核、被拒绝、商品下架）→ 自动下架喵街好价
                goodPrice.setStatus(0);
            }
        }
        
        // 批量更新
        updateBatchById(goodPriceList);
    }
}
