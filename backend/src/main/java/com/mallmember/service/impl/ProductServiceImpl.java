package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.GoodPrice;
import com.mallmember.entity.Product;
import com.mallmember.entity.Shop;
import com.mallmember.mapper.GoodPriceMapper;
import com.mallmember.mapper.ProductMapper;
import com.mallmember.mapper.ShopMapper;
import com.mallmember.service.ICategoryService;
import com.mallmember.service.IProductService;
import com.mallmember.service.ProductService;
import com.mallmember.util.DateTimeUtil;
import com.mallmember.vo.ProductVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.hutool.core.util.StrUtil;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品服务实现类
 */
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements IProductService, ProductService {
    
    @Autowired
    private ICategoryService categoryService;

    @Autowired
    private GoodPriceMapper goodPriceMapper;
    
    @Autowired
    private ShopMapper shopMapper;

    @Override
    public Map<String, Object> getProductList(Integer page, Integer size, Long categoryId, Long brandId, String type, String keyword) {
        Page<Product> pageInfo = new Page<>(page, size);
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        
        wrapper.eq("status", 1); // 只查询上架商品
        wrapper.and(w -> w.isNull("deleted").or().eq("deleted", 0)); // 排除已删除的商品
        
        // 只查询营业中店铺的商品（排除已禁用商户的商品）
        QueryWrapper<Shop> shopWrapper = new QueryWrapper<>();
        shopWrapper.eq("status", 1); // 只查营业中的店铺
        shopWrapper.eq("deleted", 0);
        List<Shop> activeShops = shopMapper.selectList(shopWrapper);
        if (activeShops.isEmpty()) {
            // 如果没有营业中的店铺，返回空结果
            Map<String, Object> emptyResponse = new HashMap<>();
            emptyResponse.put("records", new ArrayList<>());
            emptyResponse.put("total", 0);
            emptyResponse.put("pages", 0);
            emptyResponse.put("current", page);
            emptyResponse.put("size", size);
            return emptyResponse;
        }
        List<Long> activeShopIds = activeShops.stream().map(Shop::getId).collect(Collectors.toList());
        wrapper.in("shop_id", activeShopIds);
        
        if (categoryId != null) {
            wrapper.eq("category_id", categoryId);
        }
        if (brandId != null) {
            wrapper.eq("brand_id", brandId);
        }
        if (StrUtil.isNotBlank(type)) {
            wrapper.eq("product_type", type);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like("product_name", keyword);
        }
        
        wrapper.orderByDesc("sort_order", "create_time");
        Page<Product> result = this.page(pageInfo, wrapper);
        
        Map<String, Object> response = new HashMap<>();
        response.put("records", result.getRecords());
        response.put("total", result.getTotal());
        response.put("pages", result.getPages());
        response.put("current", result.getCurrent());
        response.put("size", result.getSize());
        
        return response;
    }

    @Override
    public Map<String, Object> getProductsByType(String type, Integer page, Integer size) {
        Page<Product> pageInfo = new Page<>(page, size);
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        
        wrapper.eq("status", 1);
        wrapper.eq("product_type", type);
        wrapper.orderByDesc("sort_order", "sales_count");
        
        Page<Product> result = this.page(pageInfo, wrapper);
        
        Map<String, Object> response = new HashMap<>();
        response.put("records", result.getRecords());
        response.put("total", result.getTotal());
        response.put("pages", result.getPages());
        response.put("current", result.getCurrent());
        response.put("size", result.getSize());
        
        return response;
    }

    @Override
    public Map<String, Object> getRecommendProducts(Integer limit) {
        Page<Product> pageInfo = new Page<>(1, limit);
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        
        wrapper.eq("status", 1);
        wrapper.eq("is_recommend", 1);
        wrapper.orderByDesc("sort_order", "sales_count");
        
        Page<Product> result = this.page(pageInfo, wrapper);
        
        Map<String, Object> response = new HashMap<>();
        response.put("records", result.getRecords());
        response.put("total", result.getTotal());
        
        return response;
    }

    @Override
    public Map<String, Object> getHotProducts(Integer limit) {
        Page<Product> pageInfo = new Page<>(1, limit);
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        
        wrapper.eq("status", 1);
        wrapper.orderByDesc("sales_count");
        
        Page<Product> result = this.page(pageInfo, wrapper);
        
        Map<String, Object> response = new HashMap<>();
        response.put("records", result.getRecords());
        response.put("total", result.getTotal());
        
        return response;
    }

    @Override
    public boolean updateStock(Long productId, Integer quantity, String operation) {
        Product product = this.getById(productId);
        if (product != null) {
            if ("decrease".equals(operation)) {
                if (product.getStock() >= quantity) {
                    product.setStock(product.getStock() - quantity);
                    product.setSalesCount(product.getSalesCount() + quantity);
                } else {
                    return false; // 库存不足
                }
            } else if ("increase".equals(operation)) {
                product.setStock(product.getStock() + quantity);
            }
            return this.updateById(product);
        }
        return false;
    }

    @Override
    public Map<String, Object> getProductStatistics() {
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        
        // 总商品数
        long totalProducts = this.count();
        
        // 上架商品数
        wrapper.eq("status", 1);
        long activeProducts = this.count(wrapper);
        
        // 推荐商品数
        wrapper.clear();
        wrapper.eq("status", 1).eq("is_recommend", 1);
        long recommendProducts = this.count(wrapper);
        
        // 库存预警商品数（库存少于10的商品）
        wrapper.clear();
        wrapper.eq("status", 1).lt("stock", 10);
        long lowStockProducts = this.count(wrapper);
        
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalProducts", totalProducts);
        statistics.put("activeProducts", activeProducts);
        statistics.put("recommendProducts", recommendProducts);
        statistics.put("lowStockProducts", lowStockProducts);
        
        return statistics;
    }

    // 为兼容ProductService接口添加的方法
    @Override
    public Page<Product> getPageList(int current, int size, String productName, Long categoryId, Long brandId, Long shopId, Integer status) {
        Page<Product> page = new Page<>(current, size);
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        
        if (StrUtil.isNotBlank(productName)) {
            wrapper.like("product_name", productName);
        }
        if (categoryId != null) {
            wrapper.eq("category_id", categoryId);
        }
        if (brandId != null) {
            wrapper.eq("brand_id", brandId);
        }
        if (shopId != null) {
            wrapper.eq("shop_id", shopId);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        
        wrapper.orderByDesc("create_time");
        Page<Product> result = this.page(page, wrapper);
        
        // 填充活动价信息
        fillActivityPrice(result.getRecords());
        
        return result;
    }

    /**
     * 填充商品列表的活动价信息
     * 检查商品是否在喵街好价活动中，如有则设置活动价
     */
    private void fillActivityPrice(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return;
        }
        
        LocalDateTime now = DateTimeUtil.now();
        
        for (Product product : products) {
            // 查询该商品是否有上架的喵街好价活动
            QueryWrapper<GoodPrice> wrapper = new QueryWrapper<>();
            wrapper.eq("product_id", product.getId())
                   .eq("status", 1) // 上架状态
                   .le("start_time", now) // 活动已开始
                   .ge("end_time", now); // 活动未结束
            
            GoodPrice goodPrice = goodPriceMapper.selectOne(wrapper);
            
            if (goodPrice != null && goodPrice.getCurrentPrice() != null) {
                // 设置活动价信息
                product.setActivityPrice(goodPrice.getCurrentPrice());
                product.setIsOnActivity(true);
            } else {
                product.setIsOnActivity(false);
            }
        }
    }

    @Override
    public boolean updateStock(Long productId, Integer quantity) {
        Product product = this.getById(productId);
        if (product != null) {
            product.setStock(product.getStock() + quantity);
            return this.updateById(product);
        }
        return false;
    }

    @Override
    public boolean increaseSales(Long productId, Integer quantity) {
        Product product = this.getById(productId);
        if (product != null) {
            product.setSalesCount(product.getSalesCount() + quantity);
            product.setStock(product.getStock() - quantity);
            return this.updateById(product);
        }
        return false;
    }

    @Override
    public Page<ProductVO> getPageListWithVO(int current, int size, String productName, Long categoryId, Long brandId, Long shopId, Integer status) {
        return getPageListWithVO(current, size, productName, categoryId, brandId, shopId, status, null);
    }

    @Override
    public Page<ProductVO> getPageListWithVO(int current, int size, String productName, Long categoryId, Long brandId, Long shopId, Integer status, Integer auditStatus) {
        Page<ProductVO> page = new Page<>(current, size);
        
        // 如果指定了分类ID，需要获取该分类及其所有子孙分类的ID列表
        List<Long> categoryIds = null;
        if (categoryId != null) {
            categoryIds = categoryService.getCategoryIdsWithChildren(categoryId);
        }
        
        Page<ProductVO> result = baseMapper.selectProductVOPageWithCategories(page, productName, categoryIds, brandId, shopId, status, auditStatus);
        
        // 填充活动价信息
        fillActivityPriceForVO(result.getRecords());
        
        return result;
    }

    /**
     * 填充ProductVO列表的活动价信息
     */
    private void fillActivityPriceForVO(List<ProductVO> productVOList) {
        if (productVOList == null || productVOList.isEmpty()) {
            return;
        }
        
        for (ProductVO productVO : productVOList) {
            fillSingleProductActivityPrice(productVO);
        }
    }

    @Override
    public void fillSingleProductActivityPrice(ProductVO productVO) {
        if (productVO == null) {
            return;
        }
        
        LocalDateTime now = DateTimeUtil.now();
        
        // 查询该商品关联的所有喵街好价记录（按结束时间降序，取最新的）
        QueryWrapper<GoodPrice> wrapper = new QueryWrapper<>();
        wrapper.eq("product_id", productVO.getId())
               .eq("status", 1) // 上架状态
               .orderByDesc("end_time")
               .last("LIMIT 1");
        
        GoodPrice goodPrice = goodPriceMapper.selectOne(wrapper);
        
        if (goodPrice != null) {
            productVO.setGoodPriceId(goodPrice.getId());
            
            // 判断活动状态
            if (goodPrice.getStartTime() != null && goodPrice.getEndTime() != null) {
                if (now.isBefore(goodPrice.getStartTime())) {
                    // 待生效
                    productVO.setGoodPriceStatus(2);
                    productVO.setGoodPriceStatusText("促销待生效");
                    productVO.setIsOnActivity(false);
                } else if (now.isAfter(goodPrice.getEndTime())) {
                    // 已结束
                    productVO.setGoodPriceStatus(3);
                    productVO.setGoodPriceStatusText("促销已结束");
                    productVO.setIsOnActivity(false);
                } else {
                    // 促销中
                    productVO.setGoodPriceStatus(1);
                    productVO.setGoodPriceStatusText("喵街好价促销中");
                    productVO.setActivityPrice(goodPrice.getCurrentPrice());
                    productVO.setIsOnActivity(true);
                }
            } else {
                // 时间未设置，按促销中处理
                productVO.setGoodPriceStatus(1);
                productVO.setGoodPriceStatusText("喵街好价促销中");
                productVO.setActivityPrice(goodPrice.getCurrentPrice());
                productVO.setIsOnActivity(true);
            }
        } else {
            productVO.setIsOnActivity(false);
            productVO.setGoodPriceStatus(null);
            productVO.setGoodPriceStatusText(null);
        }
    }

    @Override
    public Page<Product> getRecommendProducts(int current, int size) {
        Page<Product> page = new Page<>(current, size);
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1);
        wrapper.eq("is_recommend", 1);
        wrapper.orderByDesc("sort_order", "sales_count");
        return this.page(page, wrapper);
    }

    @Override
    public java.util.List<Map<String, Object>> getProductRanking(Integer limit) {
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1);
        wrapper.orderByDesc("sales_count");
        wrapper.last("LIMIT " + limit);
        
        java.util.List<Product> products = this.list(wrapper);
        java.util.List<Map<String, Object>> ranking = new java.util.ArrayList<>();
        
        int rank = 1;
        for (Product product : products) {
            Map<String, Object> item = new HashMap<>();
            item.put("rank", rank++);
            item.put("productId", product.getId());
            item.put("productName", product.getProductName());
            item.put("salesCount", product.getSalesCount());
            item.put("price", product.getPrice());
            item.put("mainImage", product.getMainImage());
            ranking.add(item);
        }
        
        return ranking;
    }

    @Override
    public java.util.List<Map<String, Object>> getHotProductsDetail(Integer limit) {
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1);
        wrapper.orderByDesc("sales_count");
        wrapper.last("LIMIT " + limit);
        
        java.util.List<Product> products = this.list(wrapper);
        java.util.List<Map<String, Object>> details = new java.util.ArrayList<>();
        
        for (Product product : products) {
            Map<String, Object> item = new HashMap<>();
            item.put("productId", product.getId());
            item.put("productName", product.getProductName());
            item.put("salesCount", product.getSalesCount());
            item.put("viewCount", product.getSalesCount()); // 使用销量代替浏览量
            item.put("price", product.getPrice());
            item.put("originalPrice", product.getOriginalPrice());
            item.put("mainImage", product.getMainImage());
            item.put("stock", product.getStock());
            item.put("categoryId", product.getCategoryId());
            details.add(item);
        }
        
        return details;
    }
}
