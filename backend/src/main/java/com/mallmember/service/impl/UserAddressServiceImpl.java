package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.dto.AddressDTO;
import com.mallmember.entity.UserAddress;
import com.mallmember.exception.BusinessException;
import com.mallmember.mapper.UserAddressMapper;
import com.mallmember.service.IUserAddressService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户地址服务实现
 */
@Service
public class UserAddressServiceImpl extends ServiceImpl<UserAddressMapper, UserAddress> implements IUserAddressService {
    
    @Override
    public List<UserAddress> getUserAddressList(Long userId) {
        return list(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .orderByDesc(UserAddress::getIsDefault)
                .orderByDesc(UserAddress::getCreateTime));
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserAddress addAddress(Long userId, AddressDTO addressDTO) {
        UserAddress address = new UserAddress();
        BeanUtils.copyProperties(addressDTO, address);
        address.setUserId(userId);
        
        // 如果设置为默认地址,先取消其他默认地址
        if (Boolean.TRUE.equals(addressDTO.getIsDefault())) {
            update(new LambdaUpdateWrapper<UserAddress>()
                    .eq(UserAddress::getUserId, userId)
                    .set(UserAddress::getIsDefault, false));
        }
        
        save(address);
        return address;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserAddress updateAddress(Long userId, Long addressId, AddressDTO addressDTO) {
        UserAddress address = getById(addressId);
        if (address == null) {
            throw new BusinessException("地址不存在");
        }
        
        // 管理后台：如果userId为null，使用地址原有的userId
        // 小程序端：验证userId是否匹配
        if (userId != null && !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        
        // 使用地址原有的userId（管理后台场景）
        Long targetUserId = userId != null ? userId : address.getUserId();
        
        BeanUtils.copyProperties(addressDTO, address);
        
        // 如果设置为默认地址,先取消其他默认地址
        if (Boolean.TRUE.equals(addressDTO.getIsDefault())) {
            update(new LambdaUpdateWrapper<UserAddress>()
                    .eq(UserAddress::getUserId, targetUserId)
                    .ne(UserAddress::getId, addressId)
                    .set(UserAddress::getIsDefault, false));
        }
        
        updateById(address);
        return address;
    }
    
    @Override
    public void deleteAddress(Long userId, Long addressId) {
        UserAddress address = getById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        
        removeById(addressId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Long userId, Long addressId) {
        UserAddress address = getById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        
        // 取消其他默认地址
        update(new LambdaUpdateWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .set(UserAddress::getIsDefault, false));
        
        // 设置当前地址为默认
        address.setIsDefault(1);
        updateById(address);
    }
    
    @Override
    public UserAddress getDefaultAddress(Long userId) {
        return getOne(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .eq(UserAddress::getIsDefault, true));
    }
}
