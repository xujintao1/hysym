package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.dto.ShopAuditDTO;
import com.mallmember.dto.ShopUpdateDTO;
import com.mallmember.entity.ShopAuditLog;
import com.mallmember.vo.ShopInfoVO;

/**
 * 商户审核服务接口
 */
public interface ShopAuditService {

    /**
     * 获取商户资料信息（包含待审核变更）
     *
     * @param shopId 店铺ID
     * @return 商户资料信息
     */
    ShopInfoVO getShopInfo(Long shopId);

    /**
     * 商户提交资料变更（需审核）
     *
     * @param shopId 店铺ID
     * @param userId 用户ID
     * @param dto    更新数据
     * @return 审核日志ID
     */
    Long submitShopUpdate(Long shopId, Long userId, ShopUpdateDTO dto);

    /**
     * 管理员审核商户资料
     *
     * @param dto      审核请求
     * @param auditorId 审核人ID
     */
    void auditShop(ShopAuditDTO dto, Long auditorId);

    /**
     * 获取审核历史
     *
     * @param shopId   店铺ID
     * @param page     页码
     * @param pageSize 每页大小
     * @return 审核日志分页
     */
    Page<ShopAuditLog> getAuditHistory(Long shopId, Integer page, Integer pageSize);

    /**
     * 获取待审核商户列表
     *
     * @param auditType 审核类型（CREATE/UPDATE）
     * @param page      页码
     * @param pageSize  每页大小
     * @return 待审核列表
     */
    Page<ShopAuditLog> getPendingAuditList(String auditType, Integer page, Integer pageSize);

    /**
     * 应用审核通过的变更
     *
     * @param auditLogId 审核日志ID
     * @param shopId     店铺ID
     */
    void applyApprovedChanges(Long auditLogId, Long shopId);
}
