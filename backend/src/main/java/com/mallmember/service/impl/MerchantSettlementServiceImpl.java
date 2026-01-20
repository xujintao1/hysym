package com.mallmember.service.impl;

import com.mallmember.entity.MerchantSettlementAccount;
import com.mallmember.entity.MerchantSettlementRecord;
import com.mallmember.entity.MerchantWithdrawRecord;
import com.mallmember.mapper.MerchantSettlementAccountMapper;
import com.mallmember.mapper.MerchantSettlementRecordMapper;
import com.mallmember.mapper.MerchantWithdrawRecordMapper;
import com.mallmember.service.MerchantSettlementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商户结算服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantSettlementServiceImpl implements MerchantSettlementService {
    
    private final MerchantSettlementAccountMapper accountMapper;
    private final MerchantSettlementRecordMapper recordMapper;
    private final MerchantWithdrawRecordMapper withdrawMapper;
    
    @Override
    @Transactional
    public MerchantSettlementAccount getOrCreateAccount(Long shopId, Long userId) {
        MerchantSettlementAccount account = accountMapper.getByShopId(shopId);
        if (account == null) {
            account = new MerchantSettlementAccount();
            account.setShopId(shopId);
            account.setUserId(userId);
            account.setBalance(BigDecimal.ZERO);
            account.setFrozenBalance(BigDecimal.ZERO);
            account.setTotalIncome(BigDecimal.ZERO);
            account.setTotalWithdrawn(BigDecimal.ZERO);
            account.setCreateTime(LocalDateTime.now());
            accountMapper.insert(account);
            log.info("为店铺创建结算账户 - shopId: {}, userId: {}", shopId, userId);
        }
        return account;
    }
    
    @Override
    public MerchantSettlementAccount getAccountByShopId(Long shopId) {
        return accountMapper.getByShopId(shopId);
    }
    
    @Override
    @Transactional
    public void recordIncome(Long shopId, BigDecimal amount, Long customerId, String customerNickname,
                             String paymentMethod, Long orderId, Long cashierRecordId, String remark) {
        // 1. 获取当前账户信息
        MerchantSettlementAccount account = accountMapper.getByShopId(shopId);
        if (account == null) {
            log.error("商户结算账户不存在 - shopId: {}", shopId);
            throw new RuntimeException("商户结算账户不存在");
        }
        
        BigDecimal balanceBefore = account.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(amount);
        
        // 2. 增加账户余额
        int updated = accountMapper.increaseBalance(shopId, amount);
        if (updated == 0) {
            throw new RuntimeException("更新商户结算账户失败");
        }
        
        // 3. 记录流水
        MerchantSettlementRecord record = new MerchantSettlementRecord();
        record.setShopId(shopId);
        record.setRecordType(MerchantSettlementRecord.TYPE_INCOME);
        record.setAmount(amount);
        record.setBalanceBefore(balanceBefore);
        record.setBalanceAfter(balanceAfter);
        record.setOrderId(orderId);
        record.setCashierRecordId(cashierRecordId);
        record.setCustomerUserId(customerId);
        record.setCustomerNickname(customerNickname);
        record.setPaymentMethod(paymentMethod);
        record.setRemark(remark);
        record.setCreateTime(LocalDateTime.now());
        recordMapper.insert(record);
        
        log.info("记录商户收入 - shopId: {}, amount: {}, customerId: {}, balanceAfter: {}", 
                shopId, amount, customerId, balanceAfter);
    }
    
    @Override
    @Transactional
    public void recordRefund(Long shopId, BigDecimal amount, Long orderId, String remark) {
        MerchantSettlementAccount account = accountMapper.getByShopId(shopId);
        if (account == null) {
            log.warn("商户结算账户不存在，跳过退款扣减 - shopId: {}", shopId);
            return;
        }
        
        BigDecimal balanceBefore = account.getBalance();
        
        // 如果余额不足，只扣到0
        BigDecimal actualDeduct = amount;
        if (balanceBefore.compareTo(amount) < 0) {
            actualDeduct = balanceBefore;
            log.warn("商户余额不足，实际扣减金额调整 - shopId: {}, requested: {}, actual: {}", 
                    shopId, amount, actualDeduct);
        }
        
        if (actualDeduct.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal balanceAfter = balanceBefore.subtract(actualDeduct);
            
            // 扣减余额
            accountMapper.deductForRefund(shopId, actualDeduct);
            
            // 记录流水
            MerchantSettlementRecord record = new MerchantSettlementRecord();
            record.setShopId(shopId);
            record.setRecordType(MerchantSettlementRecord.TYPE_REFUND);
            record.setAmount(actualDeduct.negate()); // 负数表示扣减
            record.setBalanceBefore(balanceBefore);
            record.setBalanceAfter(balanceAfter);
            record.setOrderId(orderId);
            record.setRemark(remark);
            record.setCreateTime(LocalDateTime.now());
            recordMapper.insert(record);
            
            log.info("记录商户退款扣减 - shopId: {}, amount: {}, orderId: {}", shopId, actualDeduct, orderId);
        }
    }
    
    @Override
    @Transactional
    public MerchantWithdrawRecord applyWithdraw(Long shopId, Long userId, BigDecimal amount, String openid) {
        // 1. 检查账户余额
        MerchantSettlementAccount account = accountMapper.getByShopId(shopId);
        if (account == null) {
            throw new RuntimeException("商户结算账户不存在");
        }
        
        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("可提现余额不足");
        }
        
        // 2. 冻结金额
        int updated = accountMapper.freezeBalance(shopId, amount);
        if (updated == 0) {
            throw new RuntimeException("冻结余额失败，请稍后重试");
        }
        
        // 3. 创建提现记录
        String withdrawNo = generateWithdrawNo();
        MerchantWithdrawRecord withdrawRecord = new MerchantWithdrawRecord();
        withdrawRecord.setWithdrawNo(withdrawNo);
        withdrawRecord.setShopId(shopId);
        withdrawRecord.setUserId(userId);
        withdrawRecord.setOpenid(openid);
        withdrawRecord.setAmount(amount);
        withdrawRecord.setFee(BigDecimal.ZERO); // 暂无手续费
        withdrawRecord.setActualAmount(amount);
        withdrawRecord.setStatus(MerchantWithdrawRecord.STATUS_PENDING);
        withdrawRecord.setApplyTime(LocalDateTime.now());
        withdrawMapper.insert(withdrawRecord);
        
        // 4. 记录流水
        MerchantSettlementRecord record = new MerchantSettlementRecord();
        record.setShopId(shopId);
        record.setRecordType(MerchantSettlementRecord.TYPE_WITHDRAW);
        record.setAmount(amount.negate()); // 负数表示支出
        record.setBalanceBefore(account.getBalance());
        record.setBalanceAfter(account.getBalance().subtract(amount));
        record.setRemark("申请提现，单号：" + withdrawNo);
        record.setCreateTime(LocalDateTime.now());
        recordMapper.insert(record);
        
        log.info("商户申请提现 - shopId: {}, amount: {}, withdrawNo: {}", shopId, amount, withdrawNo);
        
        return withdrawRecord;
    }
    
    @Override
    @Transactional
    public void handleWithdrawSuccess(String withdrawNo, String wxTransferNo) {
        MerchantWithdrawRecord record = withdrawMapper.getByWithdrawNo(withdrawNo);
        if (record == null) {
            throw new RuntimeException("提现记录不存在");
        }
        
        // 更新提现记录状态
        record.setStatus(MerchantWithdrawRecord.STATUS_SUCCESS);
        record.setWxTransferNo(wxTransferNo);
        record.setCompleteTime(LocalDateTime.now());
        withdrawMapper.updateById(record);
        
        // 更新账户：减少冻结金额，增加已提现金额
        accountMapper.withdrawSuccess(record.getShopId(), record.getAmount());
        
        log.info("提现成功 - withdrawNo: {}, wxTransferNo: {}", withdrawNo, wxTransferNo);
    }
    
    @Override
    @Transactional
    public void handleWithdrawFailed(String withdrawNo, String failReason) {
        MerchantWithdrawRecord record = withdrawMapper.getByWithdrawNo(withdrawNo);
        if (record == null) {
            throw new RuntimeException("提现记录不存在");
        }
        
        // 更新提现记录状态
        record.setStatus(MerchantWithdrawRecord.STATUS_FAILED);
        record.setFailReason(failReason);
        record.setCompleteTime(LocalDateTime.now());
        withdrawMapper.updateById(record);
        
        // 解冻金额
        accountMapper.withdrawFailed(record.getShopId(), record.getAmount());
        
        log.info("提现失败 - withdrawNo: {}, reason: {}", withdrawNo, failReason);
    }
    
    @Override
    public Map<String, Object> getSettlementStats(Long shopId) {
        Map<String, Object> stats = new HashMap<>();
        
        MerchantSettlementAccount account = accountMapper.getByShopId(shopId);
        if (account != null) {
            stats.put("balance", account.getBalance());
            stats.put("frozenBalance", account.getFrozenBalance());
            stats.put("totalIncome", account.getTotalIncome());
            stats.put("totalWithdrawn", account.getTotalWithdrawn());
        } else {
            stats.put("balance", BigDecimal.ZERO);
            stats.put("frozenBalance", BigDecimal.ZERO);
            stats.put("totalIncome", BigDecimal.ZERO);
            stats.put("totalWithdrawn", BigDecimal.ZERO);
        }
        
        // 今日收入
        stats.put("todayIncome", recordMapper.getTodayIncome(shopId));
        stats.put("todayIncomeCount", recordMapper.getTodayIncomeCount(shopId));
        
        // 本月收入
        stats.put("monthIncome", recordMapper.getMonthIncome(shopId));
        
        // 累计交易笔数（所有收入记录数量）
        stats.put("totalTransactions", recordMapper.getTotalIncomeCount(shopId));
        
        return stats;
    }
    
    @Override
    public Map<String, Object> getSettlementRecords(Long shopId, String recordType,
                                                     String startDate, String endDate,
                                                     int page, int pageSize) {
        Map<String, Object> result = new HashMap<>();
        
        int offset = (page - 1) * pageSize;
        List<MerchantSettlementRecord> records = recordMapper.getRecordList(
                shopId, recordType, startDate, endDate, offset, pageSize);
        int total = recordMapper.countRecords(shopId, recordType, startDate, endDate);
        
        result.put("records", records);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (total + pageSize - 1) / pageSize);
        
        return result;
    }
    
    @Override
    public Map<String, Object> getWithdrawRecords(Long shopId, Integer status, int page, int pageSize) {
        Map<String, Object> result = new HashMap<>();
        
        int offset = (page - 1) * pageSize;
        List<MerchantWithdrawRecord> records = withdrawMapper.getRecordList(shopId, status, offset, pageSize);
        
        result.put("records", records);
        result.put("page", page);
        result.put("pageSize", pageSize);
        
        return result;
    }
    
    /**
     * 生成提现单号
     */
    private String generateWithdrawNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        int random = (int) (Math.random() * 10000);
        return "W" + timestamp + String.format("%04d", random);
    }
}
