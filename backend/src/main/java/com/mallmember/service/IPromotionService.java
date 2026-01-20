package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.Promotion;

public interface IPromotionService extends IService<Promotion> {
    Page<Promotion> listPromotions(int current, int size, String title, String type, Integer status);
}
