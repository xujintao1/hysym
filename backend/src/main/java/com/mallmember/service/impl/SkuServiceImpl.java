package com.mallmember.service.impl;

import com.mallmember.entity.ProductSku;
import com.mallmember.mapper.ProductSkuMapper;
import com.mallmember.service.SkuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * SKU服务实现类
 */
@Service
public class SkuServiceImpl implements SkuService {
    
    @Autowired
    private ProductSkuMapper productSkuMapper;
    
    @Override
    @Transactional
    public ProductSku createSku(ProductSku sku) {
        // 检查SKU编码是否重复
        ProductSku existing = productSkuMapper.selectBySkuCode(sku.getSkuCode());
        if (existing != null) {
            throw new RuntimeException("SKU编码已存在：" + sku.getSkuCode());
        }
        
        // 设置默认值
        if (sku.getStatus() == null) {
            sku.setStatus(1); // 默认上架
        }
        if (sku.getSalesCount() == null) {
            sku.setSalesCount(0);
        }
        
        productSkuMapper.insert(sku);
        return sku;
    }
    
    @Override
    @Transactional
    public ProductSku updateSku(ProductSku sku) {
        ProductSku existing = productSkuMapper.selectById(sku.getId());
        if (existing == null) {
            throw new RuntimeException("SKU不存在");
        }
        
        productSkuMapper.update(sku);
        return productSkuMapper.selectById(sku.getId());
    }
    
    @Override
    @Transactional
    public void deleteSku(Long id) {
        ProductSku sku = productSkuMapper.selectById(id);
        if (sku == null) {
            throw new RuntimeException("SKU不存在");
        }
        
        productSkuMapper.deleteById(id);
    }
    
    @Override
    public ProductSku getSkuById(Long id) {
        return productSkuMapper.selectById(id);
    }
    
    @Override
    public List<ProductSku> getSkusByProductId(Long productId) {
        return productSkuMapper.selectByProductId(productId);
    }
    
    @Override
    @Transactional
    public boolean increaseStock(Long skuId, Integer quantity) {
        if (quantity <= 0) {
            throw new RuntimeException("数量必须大于0");
        }
        
        int rows = productSkuMapper.increaseStock(skuId, quantity);
        return rows > 0;
    }
    
    @Override
    @Transactional
    public boolean decreaseStock(Long skuId, Integer quantity) {
        if (quantity <= 0) {
            throw new RuntimeException("数量必须大于0");
        }
        
        // 使用乐观锁防止超卖：WHERE stock >= quantity
        int rows = productSkuMapper.decreaseStock(skuId, quantity);
        
        if (rows == 0) {
            // 可能是库存不足或SKU不存在
            ProductSku sku = productSkuMapper.selectById(skuId);
            if (sku == null) {
                throw new RuntimeException("SKU不存在");
            }
            if (sku.getStock() < quantity) {
                throw new RuntimeException("库存不足，当前库存：" + sku.getStock());
            }
        }
        
        return rows > 0;
    }
    
    @Override
    public List<ProductSku> getTopSalesSku(int limit) {
        return productSkuMapper.selectTopSales(limit);
    }
    
    @Override
    @Transactional
    public void onShelfSku(Long id) {
        ProductSku sku = productSkuMapper.selectById(id);
        if (sku == null) {
            throw new RuntimeException("SKU不存在");
        }
        
        sku.setStatus(1);
        productSkuMapper.update(sku);
    }
    
    @Override
    @Transactional
    public void offShelfSku(Long id) {
        ProductSku sku = productSkuMapper.selectById(id);
        if (sku == null) {
            throw new RuntimeException("SKU不存在");
        }
        
        sku.setStatus(0);
        productSkuMapper.update(sku);
    }
}
