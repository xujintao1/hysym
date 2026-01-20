package com.mallmember.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.ProductStock;
import com.mallmember.mapper.ProductStockMapper;
import com.mallmember.service.IProductStockService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品库存服务实现类
 */
@Service
public class ProductStockServiceImpl extends ServiceImpl<ProductStockMapper, ProductStock> implements IProductStockService {

    @Override
    public ProductStock getByProductId(Long productId) {
        return baseMapper.selectByProductId(productId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean decreaseStock(Long productId, Integer quantity) {
        if (quantity <= 0) {
            return false;
        }
        
        // 检查库存是否充足
        if (!checkStockSufficient(productId, quantity)) {
            return false;
        }
        
        int rows = baseMapper.decreaseStock(productId, quantity);
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean increaseStock(Long productId, Integer quantity) {
        if (quantity <= 0) {
            return false;
        }
        
        int rows = baseMapper.increaseStock(productId, quantity);
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSoldQuantity(Long productId, Integer soldQuantity) {
        if (soldQuantity < 0) {
            return false;
        }
        
        int rows = baseMapper.updateSoldQuantity(productId, soldQuantity);
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean initProductStock(Long productId, Integer stockQuantity, Integer warningStock) {
        ProductStock productStock = new ProductStock();
        productStock.setProductId(productId);
        productStock.setStockQuantity(stockQuantity);
        productStock.setSoldQuantity(0);
        productStock.setWarningStock(warningStock);
        productStock.setStockEnabled(1);
        
        return this.save(productStock);
    }

    @Override
    public boolean checkStockSufficient(Long productId, Integer quantity) {
        ProductStock stock = getByProductId(productId);
        if (stock == null || stock.getStockEnabled() == 0) {
            return true; // 未启用库存管理，默认充足
        }
        
        return stock.getStockQuantity() >= quantity;
    }

    @Override
    public boolean isStockWarning(Long productId) {
        ProductStock stock = getByProductId(productId);
        if (stock == null || stock.getStockEnabled() == 0) {
            return false; // 未启用库存管理，无需预警
        }
        
        return stock.getStockQuantity() <= stock.getWarningStock();
    }
}
