package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.GroupBuying;

public interface IGroupBuyingService extends IService<GroupBuying> {
    Page<GroupBuying> listGroupBuyings(int current, int size, Long productId, Integer status);
    
    /**
     * 获取进行中的拼团活动（小程序用）
     */
    Page<GroupBuying> listActiveGroupBuying(int current, int size);
}
