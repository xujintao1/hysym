package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.MemberLevel;
import com.mallmember.mapper.MemberLevelMapper;
import com.mallmember.service.IMemberLevelService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MemberLevelServiceImpl extends ServiceImpl<MemberLevelMapper, MemberLevel> implements IMemberLevelService {

    @Override
    public List<MemberLevel> listAllLevels() {
        LambdaQueryWrapper<MemberLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(MemberLevel::getMinPoints);
        return this.list(wrapper);
    }
}
