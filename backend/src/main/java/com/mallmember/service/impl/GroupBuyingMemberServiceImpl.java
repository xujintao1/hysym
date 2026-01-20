package com.mallmember.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.GroupBuyingMember;
import com.mallmember.mapper.GroupBuyingMemberMapper;
import com.mallmember.service.IGroupBuyingMemberService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 拼团成员服务实现类
 */
@Service
public class GroupBuyingMemberServiceImpl extends ServiceImpl<GroupBuyingMemberMapper, GroupBuyingMember>
        implements IGroupBuyingMemberService {

    @Override
    public List<GroupBuyingMember> listByGroupId(String groupId) {
        return baseMapper.selectByGroupId(groupId);
    }

    @Override
    public List<GroupBuyingMember> listByRecordId(Long recordId) {
        return baseMapper.selectByRecordId(recordId);
    }

    @Override
    public Integer countByGroupId(String groupId) {
        return baseMapper.countByGroupId(groupId);
    }
}
