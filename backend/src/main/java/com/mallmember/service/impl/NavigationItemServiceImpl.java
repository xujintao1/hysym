package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.NavigationItem;
import com.mallmember.mapper.NavigationItemMapper;
import com.mallmember.service.INavigationItemService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NavigationItemServiceImpl extends ServiceImpl<NavigationItemMapper, NavigationItem> implements INavigationItemService {

    @Override
    public List<NavigationItem> listAllItems() {
        LambdaQueryWrapper<NavigationItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(NavigationItem::getSortOrder);
        return this.list(wrapper);
    }

    @Override
    public List<NavigationItem> listActiveItems() {
        LambdaQueryWrapper<NavigationItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NavigationItem::getStatus, 1)
               .orderByAsc(NavigationItem::getSortOrder);
        return this.list(wrapper);
    }
}
