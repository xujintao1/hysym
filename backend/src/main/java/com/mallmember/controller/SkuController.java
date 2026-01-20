package com.mallmember.controller;

import com.mallmember.entity.ProductSku;
import com.mallmember.service.SkuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SKU管理Controller
 */
@RestController
@RequestMapping("/api/sku")
@CrossOrigin
public class SkuController {
    
    @Autowired
    private SkuService skuService;
    
    /**
     * 创建SKU
     * POST /api/sku
     */
    @PostMapping
    public Map<String, Object> createSku(@RequestBody ProductSku sku) {
        try {
            ProductSku created = skuService.createSku(sku);
            return success("创建成功", created);
        } catch (Exception e) {
            return error("创建失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新SKU
     * PUT /api/sku/{id}
     */
    @PutMapping("/{id}")
    public Map<String, Object> updateSku(@PathVariable Long id, @RequestBody ProductSku sku) {
        try {
            sku.setId(id);
            ProductSku updated = skuService.updateSku(sku);
            return success("更新成功", updated);
        } catch (Exception e) {
            return error("更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除SKU
     * DELETE /api/sku/{id}
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteSku(@PathVariable Long id) {
        try {
            skuService.deleteSku(id);
            return success("删除成功", null);
        } catch (Exception e) {
            return error("删除失败：" + e.getMessage());
        }
    }
    
    /**
     * 查询SKU详情
     * GET /api/sku/{id}
     */
    @GetMapping("/{id}")
    public Map<String, Object> getSkuById(@PathVariable Long id) {
        try {
            ProductSku sku = skuService.getSkuById(id);
            if (sku != null) {
                return success("查询成功", sku);
            } else {
                return error("SKU不存在");
            }
        } catch (Exception e) {
            return error("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 查询商品的SKU列表
     * GET /api/sku/product/{productId}
     */
    @GetMapping("/product/{productId}")
    public Map<String, Object> getSkusByProductId(@PathVariable Long productId) {
        try {
            List<ProductSku> skuList = skuService.getSkusByProductId(productId);
            return success("查询成功", Map.of("skuList", skuList, "total", skuList.size()));
        } catch (Exception e) {
            return error("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 增加库存
     * PUT /api/sku/{id}/stock/increase
     */
    @PutMapping("/{id}/stock/increase")
    public Map<String, Object> increaseStock(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        try {
            Integer quantity = params.get("quantity");
            if (quantity == null || quantity <= 0) {
                return error("数量必须大于0");
            }
            
            boolean success = skuService.increaseStock(id, quantity);
            if (success) {
                return success("库存增加成功", Map.of("skuId", id, "quantity", quantity));
            } else {
                return error("库存增加失败");
            }
        } catch (Exception e) {
            return error("操作失败：" + e.getMessage());
        }
    }
    
    /**
     * 扣减库存
     * PUT /api/sku/{id}/stock/decrease
     */
    @PutMapping("/{id}/stock/decrease")
    public Map<String, Object> decreaseStock(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        try {
            Integer quantity = params.get("quantity");
            if (quantity == null || quantity <= 0) {
                return error("数量必须大于0");
            }
            
            boolean success = skuService.decreaseStock(id, quantity);
            if (success) {
                return success("库存扣减成功", Map.of("skuId", id, "quantity", quantity));
            } else {
                return error("库存扣减失败");
            }
        } catch (Exception e) {
            return error("操作失败：" + e.getMessage());
        }
    }
    
    /**
     * 热销SKU排行
     * GET /api/sku/top-sales?limit=10
     */
    @GetMapping("/top-sales")
    public Map<String, Object> getTopSales(@RequestParam(defaultValue = "10") int limit) {
        try {
            List<ProductSku> topSales = skuService.getTopSalesSku(limit);
            return success("查询成功", Map.of("skuList", topSales));
        } catch (Exception e) {
            return error("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 上架SKU
     * PUT /api/sku/{id}/on-shelf
     */
    @PutMapping("/{id}/on-shelf")
    public Map<String, Object> onShelf(@PathVariable Long id) {
        try {
            skuService.onShelfSku(id);
            return success("上架成功", null);
        } catch (Exception e) {
            return error("上架失败：" + e.getMessage());
        }
    }
    
    /**
     * 下架SKU
     * PUT /api/sku/{id}/off-shelf
     */
    @PutMapping("/{id}/off-shelf")
    public Map<String, Object> offShelf(@PathVariable Long id) {
        try {
            skuService.offShelfSku(id);
            return success("下架成功", null);
        } catch (Exception e) {
            return error("下架失败：" + e.getMessage());
        }
    }
    
    // 工具方法
    private Map<String, Object> success(String message, Object data) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", message);
        result.put("data", data);
        return result;
    }
    
    private Map<String, Object> error(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", message);
        return result;
    }
}
