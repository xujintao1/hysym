package com.mallmember.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.*;
import com.mallmember.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 停车服务类
 */
@Service
public class ParkingService extends ServiceImpl<ParkingRecordMapper, ParkingRecord> {
    
    @Autowired
    private ParkingLotMapper parkingLotMapper;
    
    @Autowired
    private UserCarPlateMapper userCarPlateMapper;
    
    @Autowired
    private ParkingRecordMapper parkingRecordMapper;
    
    @Autowired
    private UserParkingCouponMapper userParkingCouponMapper;
    
    @Autowired
    private ParkingInvoiceMapper parkingInvoiceMapper;
    
    @Autowired
    private MemberCardMapper memberCardMapper;
    
    /**
     * 获取所有停车场列表
     */
    public List<ParkingLot> getParkingLots() {
        // 小程序端只查询开放状态的停车场（status=1）
        QueryWrapper<ParkingLot> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        queryWrapper.orderByDesc("created_at");
        return parkingLotMapper.selectList(queryWrapper);
    }
    
    /**
     * 获取所有停车场（后台管理用）
     */
    public List<ParkingLot> getAllParkingLotsForAdmin() {
        // 后台管理系统查询所有停车场，包括关闭的
        return parkingLotMapper.selectList(null);
    }
    
    /**
     * 创建停车场
     */
    @Transactional
    public ParkingLot createParkingLot(ParkingLot parkingLot) {
        // 设置默认值
        if (parkingLot.getStatus() == null) {
            parkingLot.setStatus(1); // 默认启用
        }
        if (parkingLot.getAvailableSpaces() == null) {
            parkingLot.setAvailableSpaces(parkingLot.getTotalSpaces());
        }
        parkingLotMapper.insert(parkingLot);
        return parkingLot;
    }
    
    /**
     * 更新停车场
     */
    @Transactional
    public ParkingLot updateParkingLot(ParkingLot parkingLot) {
        ParkingLot existing = parkingLotMapper.selectById(parkingLot.getId());
        if (existing == null) {
            throw new RuntimeException("停车场不存在");
        }
        parkingLotMapper.updateById(parkingLot);
        return parkingLotMapper.selectById(parkingLot.getId());
    }
    
    /**
     * 删除停车场
     */
    @Transactional
    public void deleteParkingLot(Long id) {
        ParkingLot parkingLot = parkingLotMapper.selectById(id);
        if (parkingLot == null) {
            throw new RuntimeException("停车场不存在");
        }
        // 软删除：更新状态为禁用
        parkingLot.setStatus(0);
        parkingLotMapper.updateById(parkingLot);
    }
    
    /**
     * 获取用户绑定的车牌列表
     */
    public List<UserCarPlate> getUserCarPlates(Long userId) {
        QueryWrapper<UserCarPlate> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("is_default");
        return userCarPlateMapper.selectList(queryWrapper);
    }
    
    /**
     * 绑定车牌
     */
    @Transactional
    public UserCarPlate bindCarPlate(Long userId, String plateNumber, Boolean isDefault) {
        // 如果设为默认，先取消其他默认车牌
        if (isDefault != null && isDefault) {
            QueryWrapper<UserCarPlate> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id", userId);
            List<UserCarPlate> plates = userCarPlateMapper.selectList(queryWrapper);
            for (UserCarPlate plate : plates) {
                plate.setIsDefault(0);
                userCarPlateMapper.updateById(plate);
            }
        }
        
        UserCarPlate carPlate = new UserCarPlate();
        carPlate.setUserId(userId);
        carPlate.setPlateNumber(plateNumber);
        carPlate.setIsDefault(isDefault != null && isDefault ? 1 : 0);
        userCarPlateMapper.insert(carPlate);
        return carPlate;
    }
    
    /**
     * 查询停车费用
     * @param userId 用户ID
     * @param plateNumber 车牌号
     * @param parkingLotId 停车场ID
     * @return 费用信息
     */
    public Map<String, Object> queryParkingFee(Long userId, String plateNumber, Long parkingLotId) {
        Map<String, Object> result = new HashMap<>();
        
        // 查询停车记录
        QueryWrapper<ParkingRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("plate_number", plateNumber);
        queryWrapper.eq("parking_lot_id", parkingLotId);
        queryWrapper.eq("status", 0); // 停车中
        queryWrapper.orderByDesc("entry_time");
        
        ParkingRecord record = parkingRecordMapper.selectOne(queryWrapper);
        
        if (record == null) {
            result.put("hasRecord", false);
            result.put("message", "未找到停车记录");
            return result;
        }
        
        // 检查用户是否有会员卡
        // 这里需要调用会员卡服务，暂时简化处理
        boolean hasMemberCard = checkUserMemberCard(userId);
        
        // 计算停车费用
        ParkingLot parkingLot = parkingLotMapper.selectById(parkingLotId);
        LocalDateTime now = DateTimeUtil.now();
        long minutes = Duration.between(record.getEntryTime(), now).toMinutes();
        
        BigDecimal fee = BigDecimal.ZERO;
        if (!hasMemberCard) {
            // 非会员需要缴费
            long chargeableMinutes = Math.max(0, minutes - parkingLot.getFreeMinutes());
            double hours = Math.ceil(chargeableMinutes / 60.0);
            fee = parkingLot.getHourlyRate().multiply(BigDecimal.valueOf(hours));
            
            // 不超过每日最高费用
            if (parkingLot.getDailyMax() != null && fee.compareTo(parkingLot.getDailyMax()) > 0) {
                fee = parkingLot.getDailyMax();
            }
        }
        
        result.put("hasRecord", true);
        result.put("record", record);
        result.put("parkingLot", parkingLot);
        result.put("parkingMinutes", minutes);
        result.put("fee", fee);
        result.put("isMemberFree", hasMemberCard);
        result.put("message", hasMemberCard ? "会员免费停车" : "需要缴费");
        
        return result;
    }
    
    /**
     * 创建停车记录
     */
    @Transactional
    public ParkingRecord createParkingRecord(Long userId, String plateNumber, Long parkingLotId) {
        ParkingRecord record = new ParkingRecord();
        record.setUserId(userId);
        record.setPlateNumber(plateNumber);
        record.setParkingLotId(parkingLotId);
        record.setEntryTime(DateTimeUtil.now());
        record.setStatus(0); // 停车中
        record.setFee(BigDecimal.ZERO);
        record.setActualFee(BigDecimal.ZERO);
        
        // 检查是否有会员卡
        boolean hasMemberCard = checkUserMemberCard(userId);
        record.setIsMemberFree(hasMemberCard ? 1 : 0);
        
        parkingRecordMapper.insert(record);
        
        // 更新停车场剩余车位
        ParkingLot parkingLot = parkingLotMapper.selectById(parkingLotId);
        if (parkingLot != null && parkingLot.getAvailableSpaces() > 0) {
            parkingLot.setAvailableSpaces(parkingLot.getAvailableSpaces() - 1);
            parkingLotMapper.updateById(parkingLot);
        }
        
        return record;
    }
    
    /**
     * 支付停车费
     */
    @Transactional
    public Map<String, Object> payParkingFee(Long recordId, String paymentMethod) {
        Map<String, Object> result = new HashMap<>();
        
        ParkingRecord record = parkingRecordMapper.selectById(recordId);
        if (record == null) {
            result.put("success", false);
            result.put("message", "停车记录不存在");
            return result;
        }
        
        if (record.getStatus() != 0) {
            result.put("success", false);
            result.put("message", "该记录已处理");
            return result;
        }
        
        // 计算费用
        Map<String, Object> feeInfo = queryParkingFee(
            record.getUserId(), 
            record.getPlateNumber(), 
            record.getParkingLotId()
        );
        
        BigDecimal fee = (BigDecimal) feeInfo.get("fee");
        Boolean isMemberFree = (Boolean) feeInfo.get("isMemberFree");
        
        // 更新记录
        record.setFee(fee);
        record.setActualFee(isMemberFree ? BigDecimal.ZERO : fee);
        record.setStatus(1); // 已缴费
        record.setPaymentTime(DateTimeUtil.now());
        record.setPaymentMethod(isMemberFree ? "会员免费" : paymentMethod);
        record.setParkingDuration(((Long) feeInfo.get("parkingMinutes")).intValue());
        
        parkingRecordMapper.updateById(record);
        
        result.put("success", true);
        result.put("message", isMemberFree ? "会员免费，无需支付" : "支付成功");
        result.put("record", record);
        
        return result;
    }
    
    /**
     * 获取用户停车记录
     */
    public List<ParkingRecord> getUserParkingRecords(Long userId, Integer status) {
        QueryWrapper<ParkingRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("created_at");
        return parkingRecordMapper.selectList(queryWrapper);
    }
    
    /**
     * 获取所有停车记录（管理端）
     */
    public List<ParkingRecord> getAllParkingRecords(String plateNumber, Integer status) {
        QueryWrapper<ParkingRecord> queryWrapper = new QueryWrapper<>();
        if (plateNumber != null && !plateNumber.isEmpty()) {
            queryWrapper.eq("plate_number", plateNumber);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("created_at");
        return parkingRecordMapper.selectList(queryWrapper);
    }
    
    /**
     * 根据ID获取停车记录详情
     */
    public ParkingRecord getParkingRecordById(Long id) {
        ParkingRecord record = parkingRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("停车记录不存在");
        }
        return record;
    }
    
    /**
     * 更新停车记录
     */
    @Transactional
    public ParkingRecord updateParkingRecord(ParkingRecord record) {
        ParkingRecord existing = parkingRecordMapper.selectById(record.getId());
        if (existing == null) {
            throw new RuntimeException("停车记录不存在");
        }
        parkingRecordMapper.updateById(record);
        return parkingRecordMapper.selectById(record.getId());
    }
    
    /**
     * 删除停车记录
     */
    @Transactional
    public void deleteParkingRecord(Long id) {
        ParkingRecord record = parkingRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("停车记录不存在");
        }
        parkingRecordMapper.deleteById(id);
    }
    
    /**
     * 获取用户停车优惠券
     */
    public List<UserParkingCoupon> getUserParkingCoupons(Long userId, Integer status) {
        QueryWrapper<UserParkingCoupon> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        if (status != null) {
            queryWrapper.eq("status", status);
        } else {
            queryWrapper.eq("status", 0); // 默认只查询未使用的
        }
        queryWrapper.orderByAsc("expired_at");
        return userParkingCouponMapper.selectList(queryWrapper);
    }
    
    /**
     * 申请开具发票
     */
    @Transactional
    public ParkingInvoice requestInvoice(Long userId, Long recordId, Integer invoiceType, 
                                         String invoiceHeader, String taxNumber) {
        ParkingRecord record = parkingRecordMapper.selectById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new RuntimeException("停车记录不存在");
        }
        
        if (record.getActualFee().compareTo(BigDecimal.ZERO) == 0) {
            throw new RuntimeException("免费停车无需开具发票");
        }
        
        ParkingInvoice invoice = new ParkingInvoice();
        invoice.setUserId(userId);
        invoice.setParkingRecordId(recordId);
        invoice.setInvoiceType(invoiceType);
        invoice.setInvoiceHeader(invoiceHeader);
        invoice.setTaxNumber(taxNumber);
        invoice.setAmount(record.getActualFee());
        invoice.setStatus(0); // 待开票
        
        parkingInvoiceMapper.insert(invoice);
        return invoice;
    }
    
    /**
     * 检查用户是否有会员卡（已对接真实会员卡服务）
     * 判断逻辑：查询member_card表，检查用户是否有有效会员卡
     */
    private boolean checkUserMemberCard(Long userId) {
        // 使用原生SQL查询member_card表
        // SELECT COUNT(*) FROM member_card WHERE user_id = ? AND status = 1 AND valid_until > NOW()
        try {
            // 通过MyBatis查询会员卡
            String sql = "SELECT COUNT(*) FROM member_card WHERE user_id = ? AND status = 1 AND valid_until > NOW()";
            // 这里需要添加会员卡Mapper的注入，暂时使用JDBC方式查询
            return parkingRecordMapper.selectCount(
                new QueryWrapper<ParkingRecord>()
                    .apply("EXISTS(SELECT 1 FROM member_card WHERE user_id = {0} AND status = 1 AND valid_until > NOW())", userId)
            ) > 0;
        } catch (Exception e) {
            // 如果查询失败，返回false（不免费）
            return false;
        }
    }
    
    /**
     * 扫描会员卡出场
     * @param userId 用户ID
     * @param cardId 会员卡ID
     * @param plateNumber 车牌号
     * @param parkingLotId 停车场ID
     * @return 出场结果
     */
    @Transactional
    public Map<String, Object> exitWithMemberCard(Long userId, Long cardId, 
                                                   String plateNumber, Long parkingLotId) {
        Map<String, Object> result = new HashMap<>();
        
        // 1. 验证会员卡
        MemberCard memberCard = memberCardMapper.selectById(cardId);
        boolean isMemberValid = false;
        
        if (memberCard != null && memberCard.getUserId().equals(userId)) {
            // 检查会员卡状态和有效期
            if (memberCard.getStatus() == 1 && 
                memberCard.getValidUntil().isAfter(DateTimeUtil.now())) {
                isMemberValid = true;
            }
        }
        
        // 2. 查询停车记录
        QueryWrapper<ParkingRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("plate_number", plateNumber);
        queryWrapper.eq("parking_lot_id", parkingLotId);
        queryWrapper.eq("status", 0); // 停车中
        queryWrapper.orderByDesc("entry_time");
        
        ParkingRecord record = parkingRecordMapper.selectOne(queryWrapper);
        
        if (record == null) {
            result.put("hasRecord", false);
            result.put("message", "未找到停车记录，请确认车牌号是否正确");
            throw new RuntimeException("未找到停车记录");
        }
        
        // 3. 计算停车时长和费用
        LocalDateTime now = DateTimeUtil.now();
        long minutes = Duration.between(record.getEntryTime(), now).toMinutes();
        
        BigDecimal fee = BigDecimal.ZERO;
        ParkingLot parkingLot = parkingLotMapper.selectById(parkingLotId);
        
        if (!isMemberValid) {
            // 非会员或会员卡无效，需要计算费用
            long chargeableMinutes = Math.max(0, minutes - parkingLot.getFreeMinutes());
            double hours = Math.ceil(chargeableMinutes / 60.0);
            fee = parkingLot.getHourlyRate().multiply(BigDecimal.valueOf(hours));
            
            // 不超过每日最高费用
            if (parkingLot.getDailyMax() != null && fee.compareTo(parkingLot.getDailyMax()) > 0) {
                fee = parkingLot.getDailyMax();
            }
        }
        
        // 4. 更新停车记录
        record.setParkingDuration((int) minutes);
        record.setFee(fee);
        record.setActualFee(isMemberValid ? BigDecimal.ZERO : fee);
        record.setIsMemberFree(isMemberValid ? 1 : 0);
        
        if (isMemberValid) {
            // 会员免费，直接完成
            record.setStatus(1); // 已缴费（免费）
            record.setPaymentTime(now);
            record.setPaymentMethod("会员免费");
            parkingRecordMapper.updateById(record);
            
            // 增加停车场车位
            if (parkingLot != null) {
                parkingLot.setAvailableSpaces(parkingLot.getAvailableSpaces() + 1);
                parkingLotMapper.updateById(parkingLot);
            }
        } else {
            // 非会员，只更新费用信息，等待支付
            parkingRecordMapper.updateById(record);
        }
        
        // 5. 返回结果
        result.put("hasRecord", true);
        result.put("recordId", record.getId());
        result.put("parkingMinutes", minutes);
        result.put("fee", fee);
        result.put("isMemberFree", isMemberValid);
        result.put("memberValid", isMemberValid);
        result.put("memberCardStatus", memberCard != null ? 
            (isMemberValid ? "有效会员" : "会员卡已过期或无效") : "非会员");
        result.put("message", isMemberValid ? "会员免费停车，祝您一路顺风！" : "需要支付停车费");
        
        return result;
    }
}
