package com.mallmember.service.impl;

import com.mallmember.entity.MerchantRepair;
import com.mallmember.mapper.MerchantRepairMapper;
import com.mallmember.service.MerchantRepairService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class MerchantRepairServiceImpl implements MerchantRepairService {
    
    @Autowired
    private MerchantRepairMapper repairMapper;
    
    @Autowired
    private com.mallmember.mapper.ShopMapper shopMapper;
    
    @Override
    public Long submitRepair(MerchantRepair repair) {
        repair.setStatus(0); // 待处理
        repairMapper.insert(repair);
        log.info("商户提交报修：merchantId={}, shopId={}, title={}", 
                 repair.getMerchantId(), repair.getShopId(), repair.getTitle());
        return repair.getId();
    }
    
    @Override
    public MerchantRepair getRepairById(Long id) {
        return repairMapper.selectById(id);
    }
    
    @Override
    public Map<String, Object> getMerchantRepairs(Long merchantId, int page, int size) {
        int offset = (page - 1) * size;
        List<MerchantRepair> list = repairMapper.selectByMerchantId(merchantId, offset, size);
        int total = repairMapper.countByMerchantId(merchantId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        result.put("hasMore", (page * size) < total);
        
        return result;
    }
    
    @Override
    public Map<String, Object> getShopRepairs(Long shopId, int page, int size) {
        int offset = (page - 1) * size;
        List<MerchantRepair> list = repairMapper.selectByShopId(shopId, offset, size);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("page", page);
        result.put("size", size);
        
        return result;
    }
    
    @Override
    public void handleRepair(Long id, Integer status, String replyContent, Long handlerId, String handlerName) {
        MerchantRepair repair = new MerchantRepair();
        repair.setId(id);
        repair.setStatus(status);
        repair.setReplyContent(replyContent);
        repair.setHandlerId(handlerId);
        repair.setHandlerName(handlerName);
        repair.setHandleTime(LocalDateTime.now());
        
        repairMapper.updateStatus(repair);
        log.info("处理报修：id={}, status={}, handlerId={}", id, status, handlerId);
    }
    
    @Override
    public Map<String, Object> getAllRepairs(int page, int size, Integer status) {
        int offset = (page - 1) * size;
        List<MerchantRepair> list;
        int total;
        
        if (status != null) {
            list = repairMapper.selectByStatus(status, offset, size);
            total = repairMapper.countAll(); // 简化实现，实际应该有countByStatus方法
        } else {
            list = repairMapper.selectAll(offset, size);
            total = repairMapper.countAll();
        }
        
        // 填充店铺的楼层和地址（包括已删除的店铺，用于历史报修记录）
        for (MerchantRepair repair : list) {
            if (repair.getShopId() != null) {
                com.mallmember.entity.Shop shop = shopMapper.selectByIdIncludeDeleted(repair.getShopId());
                if (shop != null) {
                    repair.setFloor(shop.getFloor());
                    repair.setShopAddress(shop.getAddress());
                }
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        result.put("hasMore", (page * size) < total);
        
        return result;
    }
    
    @Override
    public void deleteRepair(Long id) {
        repairMapper.deleteById(id);
        log.info("删除报修记录：id={}", id);
    }
}
