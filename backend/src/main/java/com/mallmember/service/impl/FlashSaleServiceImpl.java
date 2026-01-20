package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.FlashSale;
import com.mallmember.mapper.FlashSaleMapper;
import com.mallmember.service.FlashSaleService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;
import java.util.List;

/**
 * 限时特价服务实现
 */
@Service
public class FlashSaleServiceImpl extends ServiceImpl<FlashSaleMapper, FlashSale> 
        implements FlashSaleService {
    
    @Override
    public Page<FlashSale> getFlashSalePage(Integer current, Integer size, Integer status) {
        Page<FlashSale> page = new Page<>(current, size);
        QueryWrapper<FlashSale> wrapper = new QueryWrapper<>();
        
        if (status != null) {
            wrapper.eq("status", status);
        }
        
        wrapper.orderByDesc("sort_order", "create_time");
        
        return this.page(page, wrapper);
    }
    
    @Override
    public List<FlashSale> getActiveFlashSales() {
        LocalDateTime now = DateTimeUtil.now();
        QueryWrapper<FlashSale> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1)
               .le("start_time", now)
               .ge("end_time", now)
               .orderByDesc("sort_order");
        
        return this.list(wrapper);
    }
    
    @Override
    public boolean updateStatus(Long id, Integer status) {
        FlashSale flashSale = new FlashSale();
        flashSale.setId(id);
        flashSale.setStatus(status);
        
        return this.updateById(flashSale);
    }
    
    @Override
    public boolean incrementSoldCount(Long id, Integer quantity) {
        return this.update(
            this.lambdaUpdate()
                .setSql("sold_count = sold_count + " + quantity)
                .eq(FlashSale::getId, id)
        );
    }
    
    @Override
    public boolean checkStock(Long id, Integer quantity) {
        FlashSale flashSale = this.getById(id);
        if (flashSale == null) {
            return false;
        }
        
        // 如果库存限制为0，表示不限库存
        if (flashSale.getStockLimit() == 0) {
            return true;
        }
        
        // 检查剩余库存
        int remainingStock = flashSale.getStockLimit() - flashSale.getSoldCount();
        return remainingStock >= quantity;
    }
}
