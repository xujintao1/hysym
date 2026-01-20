package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.dto.AddressDTO;
import com.mallmember.entity.UserAddress;
import com.mallmember.service.IUserAddressService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;

/**
 * 用户地址控制器
 */
@Slf4j
@RestController
@RequestMapping({"/api/user-address", "/api/miniprogram/user/addresses"})
public class UserAddressController {

    @Autowired
    private IUserAddressService userAddressService;

    /**
     * 获取地址列表（管理后台分页查询）
     */
    @GetMapping("/list")
    public Result<IPage<UserAddress>> getAddressList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String phone) {
        
        Page<UserAddress> page = new Page<>(current, size);
        LambdaQueryWrapper<UserAddress> wrapper = new LambdaQueryWrapper<>();
        
        // 条件查询
        if (userId != null) {
            wrapper.eq(UserAddress::getUserId, userId);
        }
        if (StringUtils.hasText(name)) {
            wrapper.like(UserAddress::getReceiverName, name);
        }
        if (StringUtils.hasText(phone)) {
            wrapper.like(UserAddress::getReceiverPhone, phone);
        }
        
        wrapper.orderByDesc(UserAddress::getIsDefault)
               .orderByDesc(UserAddress::getCreateTime);
        
        IPage<UserAddress> result = userAddressService.page(page, wrapper);
        return Result.success(result);
    }
    
    /**
     * 获取用户地址列表（小程序端）
     * 支持两个路径：/my-list 和 / (空路径)
     */
    @GetMapping({"/my-list", ""})
    public Result<List<UserAddress>> getMyAddressList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("用户未登录");
        }
        List<UserAddress> addressList = userAddressService.getUserAddressList(userId);
        return Result.success(addressList);
    }

    /**
     * 通过用户ID获取地址列表（用于管理后台）
     */
    @GetMapping("/user/{userId}")
    public Result<List<UserAddress>> getAddressByUserId(@PathVariable Long userId) {
        List<UserAddress> addressList = userAddressService.getUserAddressList(userId);
        return Result.success(addressList);
    }

    /**
     * 获取地址详情
     */
    @GetMapping("/{id}")
    public Result<UserAddress> getAddressById(@PathVariable Long id) {
        UserAddress address = userAddressService.getById(id);
        if (address != null) {
            return Result.success(address);
        } else {
            return Result.error("地址不存在");
        }
    }

    /**
     * 添加地址（小程序端）
     */
    @PostMapping
    public Result<UserAddress> addAddress(@Valid @RequestBody AddressDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserAddress address = userAddressService.addAddress(userId, dto);
        return Result.success(address);
    }
    
    /**
     * 添加地址（管理后台）
     */
    @PostMapping("/admin")
    public Result<UserAddress> addAddressAdmin(@RequestBody UserAddress address) {
        boolean success = userAddressService.save(address);
        if (success) {
            return Result.success(address);
        } else {
            return Result.error("添加失败");
        }
    }

    /**
     * 更新地址（小程序端）
     */
    @PutMapping("/{id}")
    public Result<UserAddress> updateAddress(@PathVariable Long id, @Valid @RequestBody AddressDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserAddress address = userAddressService.updateAddress(userId, id, dto);
        return Result.success(address);
    }
    
    /**
     * 更新地址（管理后台）
     */
    @PutMapping("/admin/{id}")
    public Result<UserAddress> updateAddressAdmin(@PathVariable Long id, @RequestBody UserAddress address) {
        address.setId(id);
        boolean success = userAddressService.updateById(address);
        if (success) {
            return Result.success(address);
        } else {
            return Result.error("更新失败");
        }
    }

    /**
     * 删除地址（小程序端）
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteAddress(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        userAddressService.deleteAddress(userId, id);
        return Result.success("删除成功");
    }
    
    /**
     * 删除地址（管理后台）
     */
    @DeleteMapping("/admin/{id}")
    public Result<String> deleteAddressAdmin(@PathVariable Long id) {
        boolean success = userAddressService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    /**
     * 设置默认地址
     */
    @PutMapping("/{id}/default")
    public Result<String> setDefaultAddress(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        userAddressService.setDefaultAddress(userId, id);
        return Result.success("设置成功");
    }

    /**
     * 获取默认地址
     */
    @GetMapping("/default")
    public Result<UserAddress> getDefaultAddress(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserAddress address = userAddressService.getDefaultAddress(userId);
        return Result.success(address);
    }
}
