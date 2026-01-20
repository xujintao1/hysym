package com.mallmember.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.MemberLevel;

import java.util.List;

public interface IMemberLevelService extends IService<MemberLevel> {
    List<MemberLevel> listAllLevels();
}
