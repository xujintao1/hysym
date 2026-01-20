package com.mallmember.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.NavigationItem;

import java.util.List;

public interface INavigationItemService extends IService<NavigationItem> {
    List<NavigationItem> listAllItems();
    List<NavigationItem> listActiveItems();
}
