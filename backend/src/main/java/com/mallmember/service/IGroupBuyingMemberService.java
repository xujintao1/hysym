package com.mallmember.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.GroupBuyingMember;

import java.util.List;

/**
 * 拼团成员服务接口
 */
public interface IGroupBuyingMemberService extends IService<GroupBuyingMember> {

    /**
     * 根据团ID查询成员列表
     */
    List<GroupBuyingMember> listByGroupId(String groupId);

    /**
     * 根据记录ID查询成员列表
     */
    List<GroupBuyingMember> listByRecordId(Long recordId);

    /**
     * 统计团内成员数量
     */
    Integer countByGroupId(String groupId);
}
