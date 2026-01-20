package com.mallmember.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.dto.AddressDTO;
import com.mallmember.entity.UserAddress;

import java.util.List;

/**
 * 用户地址服务接口
 */
public interface IUserAddressService extends IService<UserAddress> {
    
    /**
     * 获取用户地址列表
     */
    List<UserAddress> getUserAddressList(Long userId);
    
    /**
     * 添加地址
     */
    UserAddress addAddress(Long userId, AddressDTO addressDTO);
    
    /**
     * 更新地址
     */
    UserAddress updateAddress(Long userId, Long addressId, AddressDTO addressDTO);
    
    /**
     * 删除地址
     */
    void deleteAddress(Long userId, Long addressId);
    
    /**
     * 设置默认地址
     */
    void setDefaultAddress(Long userId, Long addressId);
    
    /**
     * 获取默认地址
     */
    UserAddress getDefaultAddress(Long userId);
}
