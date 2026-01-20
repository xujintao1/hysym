package com.mallmember.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.GroupBuyingRecord;
import com.mallmember.mapper.GroupBuyingRecordMapper;
import com.mallmember.service.IGroupBuyingRecordService;
import org.springframework.stereotype.Service;

/**
 * 拼团记录服务实现类
 */
@Service
public class GroupBuyingRecordServiceImpl extends ServiceImpl<GroupBuyingRecordMapper, GroupBuyingRecord>
        implements IGroupBuyingRecordService {

    @Override
    public Page<GroupBuyingRecord> listByActivityId(Long activityId, int current, int size) {
        Page<GroupBuyingRecord> page = new Page<>(current, size);
        // 使用 MyBatis-Plus 的 lambda 查询
        return lambdaQuery()
                .eq(GroupBuyingRecord::getActivityId, activityId)
                .orderByDesc(GroupBuyingRecord::getCreateTime)
                .page(page);
    }

    @Override
    public Integer countByActivityId(Long activityId) {
        return lambdaQuery()
                .eq(GroupBuyingRecord::getActivityId, activityId)
                .count()
                .intValue();
    }

    @Override
    public Integer countSuccessByActivityId(Long activityId) {
        return baseMapper.countByActivityIdAndStatus(activityId, "success");
    }

    @Override
    public boolean cancelRecord(Long recordId) {
        GroupBuyingRecord record = getById(recordId);
        if (record != null && "forming".equals(record.getStatus())) {
            record.setStatus("failed");
            return updateById(record);
        }
        return false;
    }
}
