package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mallmember.dto.ShopAuditDTO;
import com.mallmember.dto.ShopUpdateDTO;
import com.mallmember.entity.Shop;
import com.mallmember.entity.ShopAuditLog;
import com.mallmember.entity.ShopPendingChanges;
import com.mallmember.entity.MemberUser;
import com.mallmember.entity.MerchantStaff;
import com.mallmember.mapper.MemberUserMapper;
import com.mallmember.mapper.ShopAuditLogMapper;
import com.mallmember.mapper.ShopMapper;
import com.mallmember.mapper.ShopPendingChangesMapper;
import com.mallmember.mapper.MerchantStaffMapper;
import com.mallmember.service.ShopAuditService;
import com.mallmember.vo.ShopInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商户审核服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ShopAuditServiceImpl implements ShopAuditService {

    private final ShopMapper shopMapper;
    private final ShopAuditLogMapper auditLogMapper;
    private final ShopPendingChangesMapper pendingChangesMapper;
    private final MemberUserMapper memberUserMapper;
    private final MerchantStaffMapper merchantStaffMapper;
    private final ObjectMapper objectMapper;

    @Override
    public ShopInfoVO getShopInfo(Long shopId) {
        ShopInfoVO vo = new ShopInfoVO();

        // 获取店铺信息（包括已删除的店铺，用于审核历史查看）
        // 使用原生SQL绕过@TableLogic逻辑删除过滤
        Shop shop = shopMapper.selectByIdIncludeDeleted(shopId);
        if (shop == null) {
            throw new RuntimeException("店铺不存在");
        }
        vo.setCurrentInfo(shop);

        // 获取待审核的资料变更
        QueryWrapper<ShopPendingChanges> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("shop_id", shopId);
        queryWrapper.eq("status", 0); // 只查询待审核的
        ShopPendingChanges pendingChanges = pendingChangesMapper.selectOne(queryWrapper);

        vo.setPendingChanges(pendingChanges);
        vo.setHasPendingChanges(pendingChanges != null);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitShopUpdate(Long shopId, Long userId, ShopUpdateDTO dto) {
        Shop shop = shopMapper.selectById(shopId);
        if (shop == null) {
            throw new RuntimeException("店铺不存在");
        }

        // 检查是否已有待审核的变更
        QueryWrapper<ShopPendingChanges> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("shop_id", shopId);
        queryWrapper.eq("status", 0);
        ShopPendingChanges existing = pendingChangesMapper.selectOne(queryWrapper);
        if (existing != null) {
            throw new RuntimeException("已有待审核的资料变更，请等待审核完成");
        }

        // 判断是否首次审核（新商户）
        boolean isFirstAudit = shop.getAuditStatus() == null || shop.getAuditStatus() == 0;

        // 比较变更字段
        List<String> changedFields = getChangedFields(shop, dto);
        if (changedFields.isEmpty() && !isFirstAudit) {
            throw new RuntimeException("未检测到资料变更");
        }

        // 创建审核日志
        ShopAuditLog auditLog = new ShopAuditLog();
        auditLog.setShopId(shopId);
        auditLog.setAuditType(isFirstAudit ? "CREATE" : "UPDATE");
        auditLog.setSubmitterId(userId);
        auditLog.setAuditStatus(0); // 待审核
        auditLog.setSubmitTime(LocalDateTime.now());

        try {
            // 保存旧数据和新数据（JSON格式）
            if (!isFirstAudit) {
                Map<String, Object> oldData = buildShopDataMap(shop);
                auditLog.setOldData(objectMapper.writeValueAsString(oldData));
            }

            Map<String, Object> newData = buildDtoDataMap(dto);
            auditLog.setNewData(objectMapper.writeValueAsString(newData));
            auditLog.setChangedFields(String.join(",", changedFields));

        } catch (JsonProcessingException e) {
            log.error("序列化审核数据失败", e);
            throw new RuntimeException("提交审核失败");
        }

        auditLogMapper.insert(auditLog);

        // 如果是首次审核，直接更新shop表并设置待审核状态
        if (isFirstAudit) {
            shop.setShopName(dto.getShopName());
            shop.setShopLogo(dto.getShopLogo());
            shop.setShopDesc(dto.getShopDesc());
            shop.setContactPhone(dto.getContactPhone());
            shop.setFloor(dto.getFloor());
            shop.setLocation(dto.getLocation());
            shop.setAddress(dto.getAddress());
            shop.setBusinessHours(dto.getBusinessHours());
            shop.setCategory(dto.getCategory());
            shop.setContactName(dto.getContactName());
            shop.setIdCard(dto.getIdCard());
            shop.setStorefrontImage(dto.getStorefrontImage());
            shop.setBusinessLicense(dto.getBusinessLicense());
            shop.setAuditStatus(0); // 待审核
            shop.setStatus(0); // 下架
            shopMapper.updateById(shop);
        } else {
            // 已审核通过的商户，创建待审核变更记录
            ShopPendingChanges pendingChanges = new ShopPendingChanges();
            pendingChanges.setShopId(shopId);
            pendingChanges.setAuditLogId(auditLog.getId());
            pendingChanges.setShopName(dto.getShopName());
            pendingChanges.setShopLogo(dto.getShopLogo());
            pendingChanges.setShopDesc(dto.getShopDesc());
            pendingChanges.setContactPhone(dto.getContactPhone());
            pendingChanges.setFloor(dto.getFloor());
            pendingChanges.setLocation(dto.getLocation());
            pendingChanges.setAddress(dto.getAddress());
            pendingChanges.setBusinessHours(dto.getBusinessHours());
            pendingChanges.setCategory(dto.getCategory());
            pendingChanges.setContactName(dto.getContactName());
            pendingChanges.setIdCard(dto.getIdCard());
            pendingChanges.setStorefrontImage(dto.getStorefrontImage());
            pendingChanges.setBusinessLicense(dto.getBusinessLicense());
            pendingChanges.setStatus(0); // 待审核
            pendingChangesMapper.insert(pendingChanges);

            // 更新shop表标记
            shop.setHasPendingChanges(1);
            shopMapper.updateById(shop);
        }

        log.info("商户提交资料审核 - shopId: {}, userId: {}, auditType: {}, changedFields: {}",
                shopId, userId, auditLog.getAuditType(), changedFields);

        return auditLog.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditShop(ShopAuditDTO dto, Long auditorId) {
        // 获取审核日志
        ShopAuditLog auditLog = auditLogMapper.selectById(dto.getAuditLogId());
        if (auditLog == null) {
            throw new RuntimeException("审核日志不存在");
        }

        if (auditLog.getAuditStatus() != 0) {
            throw new RuntimeException("该审核已处理，请勿重复操作");
        }

        // 获取店铺信息
        Shop shop = shopMapper.selectById(dto.getShopId());
        if (shop == null) {
            throw new RuntimeException("店铺不存在");
        }

        // 更新审核日志
        auditLog.setAuditStatus(dto.getApproved() ? 1 : 2);
        auditLog.setAuditRemark(dto.getRemark());
        auditLog.setAuditTime(LocalDateTime.now());
        auditLog.setAuditorId(auditorId);
        auditLogMapper.updateById(auditLog);

        if (dto.getApproved()) {
            // 审核通过
            handleApproved(auditLog, shop);
        } else {
            // 审核拒绝
            handleRejected(auditLog, shop, dto.getRemark());
        }

        log.info("商户审核完成 - shopId: {}, auditLogId: {}, approved: {}, auditorId: {}",
                dto.getShopId(), dto.getAuditLogId(), dto.getApproved(), auditorId);
    }

    @Override
    public Page<ShopAuditLog> getAuditHistory(Long shopId, Integer page, Integer pageSize) {
        Page<ShopAuditLog> pageParam = new Page<>(page, pageSize);
        QueryWrapper<ShopAuditLog> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("shop_id", shopId);
        queryWrapper.orderByDesc("submit_time");

        return auditLogMapper.selectPage(pageParam, queryWrapper);
    }

    @Override
    public Page<ShopAuditLog> getPendingAuditList(String auditType, Integer page, Integer pageSize) {
        Page<ShopAuditLog> pageParam = new Page<>(page, pageSize);
        QueryWrapper<ShopAuditLog> queryWrapper = new QueryWrapper<>();
        
        // 注释掉：只查询待审核的记录，改为查询所有记录
        // queryWrapper.eq("audit_status", 0);
        
        // 查询所有状态的记录，按审核状态和提交时间排序
        // 待审核的排在最前面

        if (auditType != null && !auditType.isEmpty()) {
            queryWrapper.eq("audit_type", auditType);
        }

        // 先按审核状态排序（0待审核在前），再按提交时间倒序
        queryWrapper.orderByAsc("audit_status")
                   .orderByDesc("submit_time");

        return auditLogMapper.selectPage(pageParam, queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyApprovedChanges(Long auditLogId, Long shopId) {
        log.info("开始应用审核变更 - auditLogId: {}, shopId: {}", auditLogId, shopId);
        
        // 获取待审核变更
        QueryWrapper<ShopPendingChanges> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("shop_id", shopId);
        queryWrapper.eq("audit_log_id", auditLogId);
        ShopPendingChanges pendingChanges = pendingChangesMapper.selectOne(queryWrapper);

        if (pendingChanges == null) {
            log.warn("未找到待审核变更记录 - auditLogId: {}, shopId: {}", auditLogId, shopId);
            return; // 首次审核没有pending_changes记录
        }
        
        log.info("找到待审核变更记录 - id: {}, contactName: {}", pendingChanges.getId(), pendingChanges.getContactName());

        // 应用变更到shop表
        Shop shop = shopMapper.selectById(shopId);
        if (shop != null) {
            if (pendingChanges.getShopName() != null) {
                shop.setShopName(pendingChanges.getShopName());
            }
            if (pendingChanges.getShopLogo() != null) {
                shop.setShopLogo(pendingChanges.getShopLogo());
            }
            if (pendingChanges.getShopDesc() != null) {
                shop.setShopDesc(pendingChanges.getShopDesc());
            }
            if (pendingChanges.getContactPhone() != null) {
                shop.setContactPhone(pendingChanges.getContactPhone());
            }
            if (pendingChanges.getFloor() != null) {
                shop.setFloor(pendingChanges.getFloor());
            }
            if (pendingChanges.getLocation() != null) {
                shop.setLocation(pendingChanges.getLocation());
            }
            if (pendingChanges.getAddress() != null) {
                shop.setAddress(pendingChanges.getAddress());
            }
            if (pendingChanges.getBusinessHours() != null) {
                shop.setBusinessHours(pendingChanges.getBusinessHours());
            }
            // 新增字段
            if (pendingChanges.getCategory() != null) {
                shop.setCategory(pendingChanges.getCategory());
            }
            if (pendingChanges.getContactName() != null) {
                log.info("应用contactName变更：[{}] -> [{}]", shop.getContactName(), pendingChanges.getContactName());
                shop.setContactName(pendingChanges.getContactName());
            } else {
                log.info("pendingChanges.contactName为null，不更新");
            }
            if (pendingChanges.getIdCard() != null) {
                shop.setIdCard(pendingChanges.getIdCard());
            }
            if (pendingChanges.getStorefrontImage() != null) {
                shop.setStorefrontImage(pendingChanges.getStorefrontImage());
            }
            if (pendingChanges.getBusinessLicense() != null) {
                shop.setBusinessLicense(pendingChanges.getBusinessLicense());
            }
            log.info("即将更新shop表 - shopId: {}, contactName: {}", shop.getId(), shop.getContactName());
            shopMapper.updateById(shop);
            log.info("shop表更新完成");
        }

        // 删除待审核变更记录
        pendingChangesMapper.deleteById(pendingChanges.getId());
    }

    /**
     * 处理审核通过
     */
    private void handleApproved(ShopAuditLog auditLog, Shop shop) {
        if ("CREATE".equals(auditLog.getAuditType())) {
            // 首次审核通过
            shop.setAuditStatus(1);
            shop.setAuditTime(LocalDateTime.now());
            shop.setAuditorId(auditLog.getAuditorId());
            shop.setAuditRemark("审核通过");
            shopMapper.updateById(shop);
            
            // ⭐ 关键：将店主用户的shop_id设置为新店铺ID，并创建员工记录
            if (shop.getOwnerUserId() != null) {
                MemberUser owner = memberUserMapper.selectById(shop.getOwnerUserId());
                if (owner != null) {
                    owner.setShopId(shop.getId());
                    owner.setRole("merchant_owner"); // 设置为店主角色
                    memberUserMapper.updateById(owner);
                    log.info("已绑定店主用户到店铺 - userId: {}, shopId: {}", owner.getId(), shop.getId());
                    
                    // 在merchant_staff表中创建店主记录
                    try {
                        MerchantStaff ownerStaff = new MerchantStaff();
                        ownerStaff.setShopId(shop.getId());
                        ownerStaff.setUserId(owner.getId());
                        ownerStaff.setRole("owner");
                        ownerStaff.setStatus(1);
                        ownerStaff.setJoinedAt(LocalDateTime.now());
                        ownerStaff.setCreatedAt(LocalDateTime.now());
                        merchantStaffMapper.insert(ownerStaff);
                        log.info("已在merchant_staff表中创建店主记录 - userId: {}, shopId: {}", owner.getId(), shop.getId());
                    } catch (Exception e) {
                        log.warn("创建店主员工记录失败（可能已存在） - userId: {}, shopId: {}, error: {}", owner.getId(), shop.getId(), e.getMessage());
                    }
                }
            }
        } else {
            // 资料变更审核通过 - 先应用变更，再重新获取shop对象更新审核状态
            applyApprovedChanges(auditLog.getId(), shop.getId());

            // 重新获取shop对象（因为applyApprovedChanges已经更新了shop表）
            Shop updatedShop = shopMapper.selectById(shop.getId());
            if (updatedShop != null) {
                updatedShop.setAuditStatus(1);
                updatedShop.setAuditTime(LocalDateTime.now());
                updatedShop.setAuditorId(auditLog.getAuditorId());
                updatedShop.setAuditRemark("审核通过");
                updatedShop.setHasPendingChanges(0);
                shopMapper.updateById(updatedShop);
            }
        }

        // 同步商户用户信息
        syncMerchantUserInfo(shop.getId());
        
        log.info("商户审核通过 - shopId: {}, auditType: {}", shop.getId(), auditLog.getAuditType());
    }
    
    /**
     * 同步商户用户信息（已禁用）
     * 
     * 设计决策：用户信息和商户信息保持独立，不自动同步
     * - 用户昵称：由用户自己管理（微信授权或手动修改）
     * - 用户手机：由用户自己绑定
     * - 商户负责人：在店铺信息中独立维护
     * - 商户联系电话：在店铺信息中独立维护
     * 
     * 这样设计的好处：
     * 1. 数据边界清晰：用户信息归用户，商户信息归商户
     * 2. 避免混淆：登录的人可能不是店铺负责人
     * 3. 隐私保护：用户信息不被业务信息覆盖
     */
    private void syncMerchantUserInfo(Long shopId) {
        // 不再自动同步商户信息到用户信息
        log.info("商户审核通过 - shopId: {}，用户信息与商户信息保持独立，不自动同步", shopId);
    }

    /**
     * 处理审核拒绝
     */
    private void handleRejected(ShopAuditLog auditLog, Shop shop, String remark) {
        if ("CREATE".equals(auditLog.getAuditType())) {
            // 首次审核拒绝
            shop.setAuditStatus(2);
            shop.setAuditRemark(remark);
            shop.setAuditTime(LocalDateTime.now());
            shop.setAuditorId(auditLog.getAuditorId());
            shop.setStatus(0); // 强制下架
            shopMapper.updateById(shop);
        } else {
            // 资料变更审核拒绝
            // 删除待审核变更
            QueryWrapper<ShopPendingChanges> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("shop_id", shop.getId());
            queryWrapper.eq("audit_log_id", auditLog.getId());
            pendingChangesMapper.delete(queryWrapper);

            // 更新shop表标记
            shop.setHasPendingChanges(0);
            shopMapper.updateById(shop);
        }

        log.info("商户审核拒绝 - shopId: {}, auditType: {}, remark: {}",
                shop.getId(), auditLog.getAuditType(), remark);
    }

    /**
     * 比较字段变更
     */
    private List<String> getChangedFields(Shop shop, ShopUpdateDTO dto) {
        List<String> changedFields = new ArrayList<>();

        // 添加详细的调试日志
        log.info("开始比较字段变更 - shopId: {}", shop.getId());
        log.info("现有数据 - shopName: [{}], shopLogo: [{}], shopDesc: [{}], contactPhone: [{}], address: [{}], businessHours: [{}]",
                shop.getShopName(), shop.getShopLogo(), shop.getShopDesc(), 
                shop.getContactPhone(), shop.getAddress(), shop.getBusinessHours());
        log.info("提交数据 - shopName: [{}], shopLogo: [{}], shopDesc: [{}], contactPhone: [{}], address: [{}], businessHours: [{}]",
                dto.getShopName(), dto.getShopLogo(), dto.getShopDesc(), 
                dto.getContactPhone(), dto.getAddress(), dto.getBusinessHours());

        if (!equals(shop.getShopName(), dto.getShopName())) {
            log.info("shopName字段变更：[{}] -> [{}]", shop.getShopName(), dto.getShopName());
            changedFields.add("shopName");
        }
        if (!equalsUrl(shop.getShopLogo(), dto.getShopLogo())) {
            log.info("shopLogo字段变更：[{}] -> [{}]", shop.getShopLogo(), dto.getShopLogo());
            changedFields.add("shopLogo");
        }
        if (!equals(shop.getShopDesc(), dto.getShopDesc())) {
            log.info("shopDesc字段变更：[{}] -> [{}]", shop.getShopDesc(), dto.getShopDesc());
            changedFields.add("shopDesc");
        }
        if (!equals(shop.getContactPhone(), dto.getContactPhone())) {
            log.info("contactPhone字段变更：[{}] -> [{}]", shop.getContactPhone(), dto.getContactPhone());
            changedFields.add("contactPhone");
        }
        if (!equals(shop.getFloor(), dto.getFloor())) {
            log.info("floor字段变更：[{}] -> [{}]", shop.getFloor(), dto.getFloor());
            changedFields.add("floor");
        }
        if (!equals(shop.getLocation(), dto.getLocation())) {
            log.info("location字段变更：[{}] -> [{}]", shop.getLocation(), dto.getLocation());
            changedFields.add("location");
        }
        if (!equals(shop.getAddress(), dto.getAddress())) {
            log.info("address字段变更：[{}] -> [{}]", shop.getAddress(), dto.getAddress());
            changedFields.add("address");
        }
        if (!equals(shop.getBusinessHours(), dto.getBusinessHours())) {
            log.info("businessHours字段变更：[{}] -> [{}]", shop.getBusinessHours(), dto.getBusinessHours());
            changedFields.add("businessHours");
        }
        // 新增字段比较
        if (!equals(shop.getCategory(), dto.getCategory())) {
            log.info("category字段变更：[{}] -> [{}]", shop.getCategory(), dto.getCategory());
            changedFields.add("category");
        }
        if (!equals(shop.getContactName(), dto.getContactName())) {
            log.info("contactName字段变更：[{}] -> [{}]", shop.getContactName(), dto.getContactName());
            changedFields.add("contactName");
        }
        if (!equals(shop.getIdCard(), dto.getIdCard())) {
            log.info("idCard字段变更：[{}] -> [{}]", shop.getIdCard(), dto.getIdCard());
            changedFields.add("idCard");
        }
        if (!equalsUrl(shop.getStorefrontImage(), dto.getStorefrontImage())) {
            log.info("storefrontImage字段变更：[{}] -> [{}]", shop.getStorefrontImage(), dto.getStorefrontImage());
            changedFields.add("storefrontImage");
        }
        if (!equalsUrl(shop.getBusinessLicense(), dto.getBusinessLicense())) {
            log.info("businessLicense字段变更：[{}] -> [{}]", shop.getBusinessLicense(), dto.getBusinessLicense());
            changedFields.add("businessLicense");
        }

        log.info("检测到的变更字段: {}", changedFields);
        return changedFields;
    }

    /**
     * 安全比较两个对象是否相等
     */
    private boolean equals(Object a, Object b) {
        if (a == null && b == null) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return a.equals(b);
    }

    /**
     * 比较URL路径是否相等（标准化后比较）
     * 处理完整URL和相对路径的差异
     */
    private boolean equalsUrl(String a, String b) {
        if (a == null && b == null) {
            return true;
        }
        if (a == null || b == null) {
            // 其中一个为null，另一个为空字符串也视为相等
            String nonNull = a != null ? a : b;
            return nonNull.isEmpty();
        }
        // 标准化URL：提取路径部分
        String pathA = normalizeUrl(a);
        String pathB = normalizeUrl(b);
        return pathA.equals(pathB);
    }

    /**
     * 标准化URL，提取相对路径部分
     */
    private String normalizeUrl(String url) {
        if (url == null || url.isEmpty()) {
            return "";
        }
        // 如果是完整URL，提取路径部分
        if (url.startsWith("http://") || url.startsWith("https://")) {
            int pathStart = url.indexOf("/", url.indexOf("://") + 3);
            if (pathStart > 0) {
                return url.substring(pathStart);
            }
        }
        return url;
    }

    /**
     * 构建Shop数据Map
     */
    private Map<String, Object> buildShopDataMap(Shop shop) {
        Map<String, Object> map = new HashMap<>();
        map.put("shopName", shop.getShopName());
        map.put("shopLogo", shop.getShopLogo());
        map.put("shopDesc", shop.getShopDesc());
        map.put("contactPhone", shop.getContactPhone());
        map.put("floor", shop.getFloor());
        map.put("location", shop.getLocation());
        map.put("address", shop.getAddress());
        map.put("businessHours", shop.getBusinessHours());
        map.put("category", shop.getCategory());
        map.put("contactName", shop.getContactName());
        map.put("idCard", shop.getIdCard());
        map.put("storefrontImage", shop.getStorefrontImage());
        map.put("businessLicense", shop.getBusinessLicense());
        return map;
    }

    /**
     * 构建DTO数据Map
     */
    private Map<String, Object> buildDtoDataMap(ShopUpdateDTO dto) {
        Map<String, Object> map = new HashMap<>();
        map.put("shopName", dto.getShopName());
        map.put("shopLogo", dto.getShopLogo());
        map.put("shopDesc", dto.getShopDesc());
        map.put("contactPhone", dto.getContactPhone());
        map.put("floor", dto.getFloor());
        map.put("location", dto.getLocation());
        map.put("address", dto.getAddress());
        map.put("businessHours", dto.getBusinessHours());
        map.put("category", dto.getCategory());
        map.put("contactName", dto.getContactName());
        map.put("idCard", dto.getIdCard());
        map.put("storefrontImage", dto.getStorefrontImage());
        map.put("businessLicense", dto.getBusinessLicense());
        return map;
    }
}
