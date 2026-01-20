package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.entity.Brand;
import com.mallmember.service.IBrandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 品牌管理控制器
 */
@Tag(name = "品牌管理", description = "品牌管理相关API")
@RestController
@RequestMapping("/api/brands")
public class BrandController {

    @Autowired
    private IBrandService brandService;

    @Operation(summary = "获取所有启用的品牌")
    @GetMapping("/active")
    public Result<List<Brand>> getActiveBrands() {
        List<Brand> brands = brandService.getActiveBrands();
        return Result.success(brands);
    }

    @Operation(summary = "获取品牌精选列表")
    @GetMapping("/featured")
    public Result<List<Brand>> getFeaturedBrands(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") Integer limit
    ) {
        List<Brand> brands = brandService.getFeaturedBrands(limit);
        return Result.success(brands);
    }

    @Operation(summary = "分页查询品牌列表")
    @GetMapping("/list")
    public Result<Map<String, Object>> getBrandList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status
    ) {
        Map<String, Object> result = brandService.getBrandList(current, size, keyword, status);
        return Result.success(result);
    }

    @Operation(summary = "根据ID获取品牌信息")
    @GetMapping("/{id}")
    public Result<Brand> getBrandById(@PathVariable Long id) {
        Brand brand = brandService.getById(id);
        if (brand != null) {
            return Result.success(brand);
        }
        return Result.error("品牌不存在");
    }

    @Operation(summary = "创建品牌")
    @PostMapping
    public Result<String> createBrand(@RequestBody Brand brand) {
        boolean success = brandService.save(brand);
        return success ? Result.success("品牌创建成功") : Result.error("创建失败");
    }

    @Operation(summary = "更新品牌")
    @PutMapping("/{id}")
    public Result<String> updateBrand(@PathVariable Long id, @RequestBody Brand brand) {
        brand.setId(id);
        boolean success = brandService.updateById(brand);
        return success ? Result.success("品牌更新成功") : Result.error("更新失败");
    }

    @Operation(summary = "删除品牌")
    @DeleteMapping("/{id}")
    public Result<String> deleteBrand(@PathVariable Long id) {
        boolean success = brandService.removeById(id);
        return success ? Result.success("品牌删除成功") : Result.error("删除失败");
    }
}
