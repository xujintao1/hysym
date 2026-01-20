package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.GroupBuyingRecord;

/**
 * 拼团记录服务接口
 */
public interface IGroupBuyingRecordService extends IService<GroupBuyingRecord> {

    /**
     * 根据活动ID分页查询拼团记录
     */
    Page<GroupBuyingRecord> listByActivityId(Long activityId, int current, int size);

    /**
     * 统计活动的拼团数量
     */
    Integer countByActivityId(Long activityId);

    /**
     * 统计成功的拼团数量
     */
    Integer countSuccessByActivityId(Long activityId);

    /**
     * 关闭/取消拼团
     */
    boolean cancelRecord(Long recordId);
}
