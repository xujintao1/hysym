package com.mallmember.controller;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mallmember.dto.DailyReportExportDTO;
import com.mallmember.dto.MonthlyReportExportDTO;
import com.mallmember.dto.ReconciliationExportDTO;
import com.mallmember.entity.MemberCardTransaction;
import com.mallmember.entity.Order;
import com.mallmember.entity.Refund;
import com.mallmember.entity.Shop;
import com.mallmember.mapper.MemberCardTransactionMapper;
import com.mallmember.mapper.OrderMapper;
import com.mallmember.mapper.RefundMapper;
import com.mallmember.mapper.ShopMapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.*;

/**
 * 财务管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/finance")
@CrossOrigin(originPatterns = "*", allowCredentials = "true")
public class FinanceController {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private MemberCardTransactionMapper transactionMapper;

    @Autowired
    private ShopMapper shopMapper;

    @Autowired
    private RefundMapper refundMapper;

    /**
     * 获取日报表数据
     */
    @GetMapping("/daily-report")
    public Map<String, Object> getDailyReport(@RequestParam(required = false) String date) {
        log.info("查询日报表，date={}", date);
        Map<String, Object> result = new HashMap<>();
        try {
            // 解析日期
            LocalDate targetDate = date != null ? LocalDate.parse(date) : LocalDate.now();
            log.info("解析后的日期：{}", targetDate);
            LocalDateTime startTime = targetDate.atStartOfDay();
            LocalDateTime endTime = targetDate.atTime(LocalTime.MAX);

            Map<String, Object> reportData = new HashMap<>();

            // 1. 统计线上订单（所有已支付的订单，不管支付方式）
            LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.eq(Order::getPayStatus, 1) // 已支付
                    .ge(Order::getPayTime, startTime)
                    .le(Order::getPayTime, endTime);
            
            List<Order> orders = orderMapper.selectList(orderWrapper);
            log.info("🛒 查询到{}笔线上订单", orders.size());
            orders.forEach(o -> log.info("  - 订单号:{}, 金额:{}, 支付方式:{}, 支付时间:{}", 
                    o.getOrderNo(), o.getPayAmount(), o.getPaymentType(), o.getPayTime()));
            
            // 商品销售额（所有订单）
            BigDecimal productSales = orders.stream()
                    .map(Order::getPayAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 2. 统计线下收银收入（只统计收银台的交易，排除订单支付）
            LambdaQueryWrapper<MemberCardTransaction> consumeWrapper = new LambdaQueryWrapper<>();
            consumeWrapper.eq(MemberCardTransaction::getTransactionType, 2) // 消费
                    .like(MemberCardTransaction::getRemark, "收银台") // ✅ 只统计收银台交易
                    .ge(MemberCardTransaction::getCreatedAt, startTime)
                    .le(MemberCardTransaction::getCreatedAt, endTime);
            
            List<MemberCardTransaction> consumeTransactions = transactionMapper.selectList(consumeWrapper);
            BigDecimal offlineIncome = consumeTransactions.stream()
                    .map(MemberCardTransaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 3. 统计退款金额
            LambdaQueryWrapper<MemberCardTransaction> refundWrapper = new LambdaQueryWrapper<>();
            refundWrapper.eq(MemberCardTransaction::getTransactionType, 3) // 退款
                    .ge(MemberCardTransaction::getCreatedAt, startTime)
                    .le(MemberCardTransaction::getCreatedAt, endTime);
            
            List<MemberCardTransaction> refundTransactions = transactionMapper.selectList(refundWrapper);
            BigDecimal refundAmount = refundTransactions.stream()
                    .map(MemberCardTransaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 4. 计算线上订单收入 = 商品销售额 - 退款金额
            BigDecimal onlineIncome = productSales.subtract(refundAmount);

            // 5. 统计总收入
            BigDecimal totalIncome = onlineIncome.add(offlineIncome);

            // 6. 统计交易笔数
            int transactionCount = orders.size() + consumeTransactions.size();

            // 7. 统计微信支付金额
            BigDecimal wechatAmount = BigDecimal.ZERO;
            // 线上微信支付
            wechatAmount = wechatAmount.add(
                orders.stream()
                    .filter(o -> o.getPaymentType() != null && o.getPaymentType() == 1)
                    .map(Order::getPayAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
            );
            // 线下微信支付
            wechatAmount = wechatAmount.add(
                consumeTransactions.stream()
                    .filter(t -> "WECHAT".equals(t.getPaymentMethod()))
                    .map(MemberCardTransaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
            );

            // 6. 统计会员卡支付金额
            BigDecimal cardAmount = BigDecimal.ZERO;
            // 线上余额支付
            cardAmount = cardAmount.add(
                orders.stream()
                    .filter(o -> o.getPaymentType() != null && o.getPaymentType() == 2)
                    .map(Order::getPayAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
            );
            // 线下会员卡支付
            cardAmount = cardAmount.add(
                consumeTransactions.stream()
                    .filter(t -> "CARD".equals(t.getPaymentMethod()))
                    .map(MemberCardTransaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
            );

            // 7. 计算支付方式占比
            int wechatPercent = 0;
            int cardPercent = 0;
            if (totalIncome.compareTo(BigDecimal.ZERO) > 0) {
                wechatPercent = wechatAmount.multiply(new BigDecimal("100"))
                        .divide(totalIncome, 0, RoundingMode.HALF_UP).intValue();
                cardPercent = 100 - wechatPercent;
            }

            // 8. 统计会员卡充值
            LambdaQueryWrapper<MemberCardTransaction> rechargeWrapper = new LambdaQueryWrapper<>();
            rechargeWrapper.eq(MemberCardTransaction::getTransactionType, 1) // 充值
                    .ge(MemberCardTransaction::getCreatedAt, startTime)
                    .le(MemberCardTransaction::getCreatedAt, endTime);
            
            List<MemberCardTransaction> rechargeTransactions = transactionMapper.selectList(rechargeWrapper);
            BigDecimal cardRecharge = rechargeTransactions.stream()
                    .map(MemberCardTransaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 9. 统计优惠券抵扣
            BigDecimal couponDiscount = orders.stream()
                    .map(o -> o.getDiscountAmount() != null ? o.getDiscountAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 组装数据
            reportData.put("totalIncome", totalIncome);
            reportData.put("onlineIncome", onlineIncome);
            reportData.put("offlineIncome", offlineIncome);
            reportData.put("transactionCount", transactionCount);
            reportData.put("wechatAmount", wechatAmount);
            reportData.put("wechatPercent", wechatPercent);
            reportData.put("cardAmount", cardAmount);
            reportData.put("cardPercent", cardPercent);
            reportData.put("productSales", productSales);
            reportData.put("cardRecharge", cardRecharge);
            reportData.put("refundAmount", refundAmount);
            reportData.put("couponDiscount", couponDiscount);

            result.put("code", 200);
            result.put("data", reportData);
            result.put("message", "获取日报表成功");
        } catch (Exception e) {
            log.error("获取日报表失败", e);
            result.put("code", 500);
            result.put("message", "获取日报表失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 获取月报表数据
     */
    @GetMapping("/monthly-report")
    public Map<String, Object> getMonthlyReport(@RequestParam(required = false) String month) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 解析月份
            YearMonth targetMonth = month != null ? YearMonth.parse(month) : YearMonth.now();
            LocalDate startDate = targetMonth.atDay(1);
            LocalDate endDate = targetMonth.atEndOfMonth();
            LocalDateTime startTime = startDate.atStartOfDay();
            LocalDateTime endTime = endDate.atTime(LocalTime.MAX);

            Map<String, Object> reportData = new HashMap<>();

            // 1. 统计线上订单收入
            LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.eq(Order::getPayStatus, 1)
                    .ge(Order::getPayTime, startTime)
                    .le(Order::getPayTime, endTime);
            
            List<Order> orders = orderMapper.selectList(orderWrapper);
            BigDecimal onlineIncome = orders.stream()
                    .map(Order::getPayAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 2. 统计线下收银收入（只统计收银台交易）
            LambdaQueryWrapper<MemberCardTransaction> consumeWrapper = new LambdaQueryWrapper<>();
            consumeWrapper.eq(MemberCardTransaction::getTransactionType, 2)
                    .like(MemberCardTransaction::getRemark, "收银台") // ✅ 只统计收银台交易
                    .ge(MemberCardTransaction::getCreatedAt, startTime)
                    .le(MemberCardTransaction::getCreatedAt, endTime);
            
            List<MemberCardTransaction> consumeTransactions = transactionMapper.selectList(consumeWrapper);
            BigDecimal offlineIncome = consumeTransactions.stream()
                    .map(MemberCardTransaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 3. 统计总收入
            BigDecimal totalIncome = onlineIncome.add(offlineIncome);

            // 4. 计算日均收入
            int daysInMonth = targetMonth.lengthOfMonth();
            BigDecimal avgDailyIncome = totalIncome.divide(
                new BigDecimal(daysInMonth), 2, RoundingMode.HALF_UP
            );

            // 5. 统计交易笔数
            int transactionCount = orders.size() + consumeTransactions.size();

            // 6. 统计活跃用户数（有交易的用户数）
            Set<Long> activeUsers = new HashSet<>();
            orders.forEach(o -> activeUsers.add(o.getUserId()));
            consumeTransactions.forEach(t -> activeUsers.add(t.getUserId()));

            // 7. 生成每日收入趋势数据
            List<Map<String, Object>> dailyData = new ArrayList<>();
            for (int day = 1; day <= daysInMonth; day++) {
                LocalDate currentDate = targetMonth.atDay(day);
                LocalDateTime dayStart = currentDate.atStartOfDay();
                LocalDateTime dayEnd = currentDate.atTime(LocalTime.MAX);

                // 统计当天线上收入
                BigDecimal dayOnlineIncome = orders.stream()
                        .filter(o -> o.getPayTime() != null 
                            && !o.getPayTime().isBefore(dayStart)
                            && !o.getPayTime().isAfter(dayEnd))
                        .map(Order::getPayAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                // 统计当天线下收入
                BigDecimal dayOfflineIncome = consumeTransactions.stream()
                        .filter(t -> t.getCreatedAt() != null
                            && !t.getCreatedAt().isBefore(dayStart)
                            && !t.getCreatedAt().isAfter(dayEnd))
                        .map(MemberCardTransaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal dayIncome = dayOnlineIncome.add(dayOfflineIncome);

                Map<String, Object> dayData = new HashMap<>();
                dayData.put("day", day);
                dayData.put("income", dayIncome.setScale(2, RoundingMode.HALF_UP));
                dailyData.add(dayData);
            }

            // 组装数据
            reportData.put("totalIncome", totalIncome);
            reportData.put("avgDailyIncome", avgDailyIncome);
            reportData.put("transactionCount", transactionCount);
            reportData.put("activeUsers", activeUsers.size());
            reportData.put("dailyData", dailyData);

            result.put("code", 200);
            result.put("data", reportData);
            result.put("message", "获取月报表成功");
        } catch (Exception e) {
            log.error("获取月报表失败", e);
            result.put("code", 500);
            result.put("message", "获取月报表失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 执行对账
     */
    @GetMapping("/reconciliation")
    public Map<String, Object> reconciliation(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String type) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 解析日期
            LocalDate targetDate = date != null ? LocalDate.parse(date) : LocalDate.now();
            LocalDateTime startTime = targetDate.atStartOfDay();
            LocalDateTime endTime = targetDate.atTime(LocalTime.MAX);

            BigDecimal systemAmount = BigDecimal.ZERO;

            // 根据类型统计
            if ("online".equals(type)) {
                // 只统计线上订单
                LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
                orderWrapper.eq(Order::getPayStatus, 1)
                        .ge(Order::getPayTime, startTime)
                        .le(Order::getPayTime, endTime);
                
                List<Order> orders = orderMapper.selectList(orderWrapper);
                systemAmount = orders.stream()
                        .map(Order::getPayAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
            } else if ("offline".equals(type)) {
                // 只统计线下收银（收银台交易）
                LambdaQueryWrapper<MemberCardTransaction> consumeWrapper = new LambdaQueryWrapper<>();
                consumeWrapper.eq(MemberCardTransaction::getTransactionType, 2)
                        .like(MemberCardTransaction::getRemark, "收银台") // ✅ 只统计收银台交易
                        .ge(MemberCardTransaction::getCreatedAt, startTime)
                        .le(MemberCardTransaction::getCreatedAt, endTime);
                
                List<MemberCardTransaction> transactions = transactionMapper.selectList(consumeWrapper);
                systemAmount = transactions.stream()
                        .map(MemberCardTransaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
            } else {
                // 统计全部
                LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
                orderWrapper.eq(Order::getPayStatus, 1)
                        .ge(Order::getPayTime, startTime)
                        .le(Order::getPayTime, endTime);
                
                List<Order> orders = orderMapper.selectList(orderWrapper);
                BigDecimal onlineAmount = orders.stream()
                        .map(Order::getPayAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                LambdaQueryWrapper<MemberCardTransaction> consumeWrapper = new LambdaQueryWrapper<>();
                consumeWrapper.eq(MemberCardTransaction::getTransactionType, 2)
                        .like(MemberCardTransaction::getRemark, "收银台") // ✅ 只统计收银台交易
                        .ge(MemberCardTransaction::getCreatedAt, startTime)
                        .le(MemberCardTransaction::getCreatedAt, endTime);
                
                List<MemberCardTransaction> transactions = transactionMapper.selectList(consumeWrapper);
                BigDecimal offlineAmount = transactions.stream()
                        .map(MemberCardTransaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                systemAmount = onlineAmount.add(offlineAmount);
            }

            Map<String, Object> data = new HashMap<>();
            data.put("systemAmount", systemAmount.setScale(2, RoundingMode.HALF_UP));
            data.put("date", date);
            data.put("type", type);

            result.put("code", 200);
            result.put("data", data);
            result.put("message", "对账成功");
        } catch (Exception e) {
            log.error("对账失败", e);
            result.put("code", 500);
            result.put("message", "对账失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 导出日报表
     */
    @GetMapping("/daily-report/export")
    public void exportDailyReport(HttpServletResponse response, @RequestParam(required = false) String date) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("日报表_" + (date != null ? date : LocalDate.now()), "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        try {
            // 解析日期
            LocalDate targetDate = date != null ? LocalDate.parse(date) : LocalDate.now();
            LocalDateTime startTime = targetDate.atStartOfDay();
            LocalDateTime endTime = targetDate.atTime(LocalTime.MAX);

            // 1. 统计线上订单收入
            LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.eq(Order::getPayStatus, 1)
                    .ge(Order::getPayTime, startTime)
                    .le(Order::getPayTime, endTime);
            
            List<Order> orders = orderMapper.selectList(orderWrapper);
            BigDecimal onlineIncome = orders.stream()
                    .map(Order::getPayAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 2. 统计线下收银收入（只统计收银台交易）
            LambdaQueryWrapper<MemberCardTransaction> consumeWrapper = new LambdaQueryWrapper<>();
            consumeWrapper.eq(MemberCardTransaction::getTransactionType, 2)
                    .like(MemberCardTransaction::getRemark, "收银台") // ✅ 只统计收银台交易
                    .ge(MemberCardTransaction::getCreatedAt, startTime)
                    .le(MemberCardTransaction::getCreatedAt, endTime);
            
            List<MemberCardTransaction> consumeTransactions = transactionMapper.selectList(consumeWrapper);
            BigDecimal offlineIncome = consumeTransactions.stream()
                    .map(MemberCardTransaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 3. 统计总收入
            BigDecimal totalIncome = onlineIncome.add(offlineIncome);

            // 4. 统计交易笔数
            int transactionCount = orders.size() + consumeTransactions.size();

            // 5. 统计微信支付
            BigDecimal wechatAmount = BigDecimal.ZERO;
            wechatAmount = wechatAmount.add(
                orders.stream()
                    .filter(o -> o.getPaymentType() != null && o.getPaymentType() == 1)
                    .map(Order::getPayAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
            );
            wechatAmount = wechatAmount.add(
                consumeTransactions.stream()
                    .filter(t -> "WECHAT".equals(t.getPaymentMethod()))
                    .map(MemberCardTransaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
            );

            // 6. 统计会员卡支付
            BigDecimal cardAmount = BigDecimal.ZERO;
            cardAmount = cardAmount.add(
                orders.stream()
                    .filter(o -> o.getPaymentType() != null && o.getPaymentType() == 2)
                    .map(Order::getPayAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
            );
            cardAmount = cardAmount.add(
                consumeTransactions.stream()
                    .filter(t -> "CARD".equals(t.getPaymentMethod()))
                    .map(MemberCardTransaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
            );

            // 7. 计算占比
            int wechatPercent = 0;
            int cardPercent = 0;
            if (totalIncome.compareTo(BigDecimal.ZERO) > 0) {
                wechatPercent = wechatAmount.multiply(new BigDecimal("100"))
                        .divide(totalIncome, 0, RoundingMode.HALF_UP).intValue();
                cardPercent = 100 - wechatPercent;
            }

            // 8. 统计会员卡充值
            LambdaQueryWrapper<MemberCardTransaction> rechargeWrapper = new LambdaQueryWrapper<>();
            rechargeWrapper.eq(MemberCardTransaction::getTransactionType, 1)
                    .ge(MemberCardTransaction::getCreatedAt, startTime)
                    .le(MemberCardTransaction::getCreatedAt, endTime);
            
            List<MemberCardTransaction> rechargeTransactions = transactionMapper.selectList(rechargeWrapper);
            BigDecimal cardRecharge = rechargeTransactions.stream()
                    .map(MemberCardTransaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 9. 统计退款
            LambdaQueryWrapper<MemberCardTransaction> refundWrapper = new LambdaQueryWrapper<>();
            refundWrapper.eq(MemberCardTransaction::getTransactionType, 3)
                    .ge(MemberCardTransaction::getCreatedAt, startTime)
                    .le(MemberCardTransaction::getCreatedAt, endTime);
            
            List<MemberCardTransaction> refundTransactions = transactionMapper.selectList(refundWrapper);
            BigDecimal refundAmount = refundTransactions.stream()
                    .map(MemberCardTransaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 10. 统计优惠券
            BigDecimal couponDiscount = orders.stream()
                    .map(o -> o.getDiscountAmount() != null ? o.getDiscountAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 组装导出数据
            DailyReportExportDTO exportData = new DailyReportExportDTO();
            exportData.setDate(targetDate.toString());
            exportData.setTotalIncome(totalIncome);
            exportData.setOnlineIncome(onlineIncome);
            exportData.setOfflineIncome(offlineIncome);
            exportData.setTransactionCount(transactionCount);
            exportData.setWechatAmount(wechatAmount);
            exportData.setWechatPercent(wechatPercent + "%");
            exportData.setCardAmount(cardAmount);
            exportData.setCardPercent(cardPercent + "%");
            exportData.setProductSales(onlineIncome);
            exportData.setCardRecharge(cardRecharge);
            exportData.setRefundAmount(refundAmount);
            exportData.setCouponDiscount(couponDiscount);

            List<DailyReportExportDTO> exportList = Collections.singletonList(exportData);

            EasyExcel.write(response.getOutputStream(), DailyReportExportDTO.class)
                    .sheet("日报表")
                    .doWrite(exportList);

        } catch (Exception e) {
            log.error("导出日报表失败", e);
            response.reset();
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            response.getWriter().println("{\"code\":500,\"message\":\"导出失败:" + e.getMessage() + "\"}");
        }
    }

    /**
     * 导出月报表
     */
    @GetMapping("/monthly-report/export")
    public void exportMonthlyReport(HttpServletResponse response, @RequestParam(required = false) String month) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("月报表_" + (month != null ? month : YearMonth.now()), "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        try {
            // 解析月份
            YearMonth targetMonth = month != null ? YearMonth.parse(month) : YearMonth.now();
            int daysInMonth = targetMonth.lengthOfMonth();

            // 生成每日数据
            List<MonthlyReportExportDTO> exportList = new ArrayList<>();
            
            for (int day = 1; day <= daysInMonth; day++) {
                LocalDate currentDate = targetMonth.atDay(day);
                LocalDateTime dayStart = currentDate.atStartOfDay();
                LocalDateTime dayEnd = currentDate.atTime(LocalTime.MAX);

                // 统计当天线上收入
                LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
                orderWrapper.eq(Order::getPayStatus, 1)
                        .ge(Order::getPayTime, dayStart)
                        .le(Order::getPayTime, dayEnd);
                List<Order> dayOrders = orderMapper.selectList(orderWrapper);
                BigDecimal dayOnlineIncome = dayOrders.stream()
                        .map(Order::getPayAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                // 统计当天线下收入（只统计收银台交易）
                LambdaQueryWrapper<MemberCardTransaction> consumeWrapper = new LambdaQueryWrapper<>();
                consumeWrapper.eq(MemberCardTransaction::getTransactionType, 2)
                        .like(MemberCardTransaction::getRemark, "收银台") // ✅ 只统计收银台交易
                        .ge(MemberCardTransaction::getCreatedAt, dayStart)
                        .le(MemberCardTransaction::getCreatedAt, dayEnd);
                List<MemberCardTransaction> dayTransactions = transactionMapper.selectList(consumeWrapper);
                BigDecimal dayOfflineIncome = dayTransactions.stream()
                        .map(MemberCardTransaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal dayIncome = dayOnlineIncome.add(dayOfflineIncome);
                int dayTransactionCount = dayOrders.size() + dayTransactions.size();

                // 统计活跃用户
                Set<Long> dayActiveUsers = new HashSet<>();
                dayOrders.forEach(o -> dayActiveUsers.add(o.getUserId()));
                dayTransactions.forEach(t -> dayActiveUsers.add(t.getUserId()));

                MonthlyReportExportDTO exportData = new MonthlyReportExportDTO();
                exportData.setDate(currentDate.toString());
                exportData.setIncome(dayIncome);
                exportData.setOnlineIncome(dayOnlineIncome);
                exportData.setOfflineIncome(dayOfflineIncome);
                exportData.setTransactionCount(dayTransactionCount);
                exportData.setActiveUsers(dayActiveUsers.size());

                exportList.add(exportData);
            }

            EasyExcel.write(response.getOutputStream(), MonthlyReportExportDTO.class)
                    .sheet("月报表")
                    .doWrite(exportList);

        } catch (Exception e) {
            log.error("导出月报表失败", e);
            response.reset();
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            response.getWriter().println("{\"code\":500,\"message\":\"导出失败:" + e.getMessage() + "\"}");
        }
    }

    /**
     * 导出对账单
     */
    @GetMapping("/reconciliation/export")
    public void exportReconciliation(
            HttpServletResponse response,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) BigDecimal actualAmount) throws IOException {
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("对账单_" + (date != null ? date : LocalDate.now()), "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        try {
            // 解析日期
            LocalDate targetDate = date != null ? LocalDate.parse(date) : LocalDate.now();
            LocalDateTime startTime = targetDate.atStartOfDay();
            LocalDateTime endTime = targetDate.atTime(LocalTime.MAX);

            BigDecimal systemAmount = BigDecimal.ZERO;
            String typeText = "全部";

            // 根据类型统计
            if ("online".equals(type)) {
                typeText = "线上订单";
                LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
                orderWrapper.eq(Order::getPayStatus, 1)
                        .ge(Order::getPayTime, startTime)
                        .le(Order::getPayTime, endTime);
                
                List<Order> orders = orderMapper.selectList(orderWrapper);
                systemAmount = orders.stream()
                        .map(Order::getPayAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
            } else if ("offline".equals(type)) {
                typeText = "线下收银";
                LambdaQueryWrapper<MemberCardTransaction> consumeWrapper = new LambdaQueryWrapper<>();
                consumeWrapper.eq(MemberCardTransaction::getTransactionType, 2)
                        .like(MemberCardTransaction::getRemark, "收银台") // ✅ 只统计收银台交易
                        .ge(MemberCardTransaction::getCreatedAt, startTime)
                        .le(MemberCardTransaction::getCreatedAt, endTime);
                
                List<MemberCardTransaction> transactions = transactionMapper.selectList(consumeWrapper);
                systemAmount = transactions.stream()
                        .map(MemberCardTransaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
            } else {
                // 统计全部
                LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
                orderWrapper.eq(Order::getPayStatus, 1)
                        .ge(Order::getPayTime, startTime)
                        .le(Order::getPayTime, endTime);
                
                List<Order> orders = orderMapper.selectList(orderWrapper);
                BigDecimal onlineAmount = orders.stream()
                        .map(Order::getPayAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                LambdaQueryWrapper<MemberCardTransaction> consumeWrapper = new LambdaQueryWrapper<>();
                consumeWrapper.eq(MemberCardTransaction::getTransactionType, 2)
                        .like(MemberCardTransaction::getRemark, "收银台") // ✅ 只统计收银台交易
                        .ge(MemberCardTransaction::getCreatedAt, startTime)
                        .le(MemberCardTransaction::getCreatedAt, endTime);
                
                List<MemberCardTransaction> transactions = transactionMapper.selectList(consumeWrapper);
                BigDecimal offlineAmount = transactions.stream()
                        .map(MemberCardTransaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                systemAmount = onlineAmount.add(offlineAmount);
            }

            // 计算差异
            BigDecimal actual = actualAmount != null ? actualAmount : systemAmount;
            BigDecimal difference = actual.subtract(systemAmount);
            String status = difference.compareTo(BigDecimal.ZERO) == 0 ? "账目一致" : "存在差异";
            String remark = difference.compareTo(BigDecimal.ZERO) == 0 
                ? "对账完成，账目一致" 
                : "差异金额: " + difference + "元，请核查";

            // 组装导出数据
            ReconciliationExportDTO exportData = new ReconciliationExportDTO();
            exportData.setDate(targetDate.toString());
            exportData.setType(typeText);
            exportData.setSystemAmount(systemAmount);
            exportData.setActualAmount(actual);
            exportData.setDifference(difference);
            exportData.setStatus(status);
            exportData.setRemark(remark);

            List<ReconciliationExportDTO> exportList = Collections.singletonList(exportData);

            EasyExcel.write(response.getOutputStream(), ReconciliationExportDTO.class)
                    .sheet("对账单")
                    .doWrite(exportList);

        } catch (Exception e) {
            log.error("导出对账单失败", e);
            response.reset();
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            response.getWriter().println("{\"code\":500,\"message\":\"导出失败:" + e.getMessage() + "\"}");
        }
    }

    /**
     * 获取店铺营业额报表数据（包含线上订单 + 线下收银）
     */
    @GetMapping("/shop-revenue")
    public Map<String, Object> getShopRevenueReport(
            @RequestParam(required = false) Long shopId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        log.info("查询店铺营业额报表: shopId={}, startDate={}, endDate={}", shopId, startDate, endDate);
        Map<String, Object> result = new HashMap<>();
        try {
            // 预加载所有店铺信息
            Map<Long, String> shopNameMap = new HashMap<>();
            Map<Long, Shop> shopInfoMap = new HashMap<>();
            List<Shop> allShops = shopMapper.selectList(null);
            for (Shop shop : allShops) {
                shopNameMap.put(shop.getId(), shop.getShopName());
                shopInfoMap.put(shop.getId(), shop);
            }
            
            // 按店铺分组统计
            Map<Long, Map<String, Object>> shopStats = new LinkedHashMap<>();
            
            // 先初始化所有店铺的统计数据（确保每个店铺都显示）
            for (Shop shop : allShops) {
                if (shopId == null || shop.getId().equals(shopId)) {
                    Map<String, Object> stat = getOrCreateShopStat(shopStats, shop.getId(), shopNameMap);
                    // 添加楼层、区域、店铺地址
                    stat.put("floor", shop.getFloor());
                    stat.put("location", shop.getLocation());
                    stat.put("address", shop.getAddress());
                }
            }
            
            // ========== 1. 统计线上订单（Order表）==========
            // 1.1 统计有效订单（不含已取消和全额退款）- 用于订单数
            LambdaQueryWrapper<Order> validOrderWrapper = new LambdaQueryWrapper<>();
            validOrderWrapper.eq(Order::getPayStatus, 1);
            validOrderWrapper.notIn(Order::getOrderStatus, 5, 6);  // 排除已取消和全额退款
            if (shopId != null) {
                validOrderWrapper.eq(Order::getShopId, shopId);
            }
            if (startDate != null && !startDate.isEmpty()) {
                validOrderWrapper.ge(Order::getCreateTime, startDate + " 00:00:00");
            }
            if (endDate != null && !endDate.isEmpty()) {
                validOrderWrapper.le(Order::getCreateTime, endDate + " 23:59:59");
            }
            List<Order> validOrders = orderMapper.selectList(validOrderWrapper);
            
            // 1.2 统计所有已支付订单（包含退款订单）- 用于销售额
            LambdaQueryWrapper<Order> allOrderWrapper = new LambdaQueryWrapper<>();
            allOrderWrapper.eq(Order::getPayStatus, 1);
            allOrderWrapper.ne(Order::getOrderStatus, 5);  // 只排除已取消，保留退款订单
            if (shopId != null) {
                allOrderWrapper.eq(Order::getShopId, shopId);
            }
            if (startDate != null && !startDate.isEmpty()) {
                allOrderWrapper.ge(Order::getCreateTime, startDate + " 00:00:00");
            }
            if (endDate != null && !endDate.isEmpty()) {
                allOrderWrapper.le(Order::getCreateTime, endDate + " 23:59:59");
            }
            List<Order> allOrders = orderMapper.selectList(allOrderWrapper);
            
            // 1.3 统计退款金额（从Refund表获取，按退款完成时间统计）
            // 构建查询：关联order表获取shop_id
            LambdaQueryWrapper<Refund> refundWrapper = new LambdaQueryWrapper<>();
            refundWrapper.eq(Refund::getStatus, 4);  // 4-已退款（已完成的退款）
            if (startDate != null && !startDate.isEmpty()) {
                try {
                    LocalDateTime start = LocalDateTime.parse(startDate + " 00:00:00", 
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    refundWrapper.ge(Refund::getRefundTime, start);
                } catch (Exception e) {
                    log.warn("解析退款开始日期失败: {}", startDate);
                }
            }
            if (endDate != null && !endDate.isEmpty()) {
                try {
                    LocalDateTime end = LocalDateTime.parse(endDate + " 23:59:59",
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    refundWrapper.le(Refund::getRefundTime, end);
                } catch (Exception e) {
                    log.warn("解析退款结束日期失败: {}", endDate);
                }
            }
            List<Refund> refundList = refundMapper.selectList(refundWrapper);
            
            // 建立orderId到shopId的映射
            Set<Long> refundOrderIds = refundList.stream()
                .map(Refund::getOrderId)
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet());
            Map<Long, Long> orderShopMap = new HashMap<>();
            if (!refundOrderIds.isEmpty()) {
                LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
                orderWrapper.in(Order::getId, refundOrderIds);
                List<Order> refundRelatedOrders = orderMapper.selectList(orderWrapper);
                for (Order o : refundRelatedOrders) {
                    orderShopMap.put(o.getId(), o.getShopId());
                }
            }
            
            // 统计有效订单数
            for (Order order : validOrders) {
                Long sid = order.getShopId() != null ? order.getShopId() : 0L;
                Map<String, Object> stat = getOrCreateShopStat(shopStats, sid, shopNameMap);
                stat.put("orderCount", (Integer)stat.get("orderCount") + 1);
            }
            
            // 统计销售额（包含退款订单）
            for (Order order : allOrders) {
                Long sid = order.getShopId() != null ? order.getShopId() : 0L;
                Map<String, Object> stat = getOrCreateShopStat(shopStats, sid, shopNameMap);
                BigDecimal payAmount = order.getPayAmount() != null ? order.getPayAmount() : BigDecimal.ZERO;
                stat.put("salesAmount", ((BigDecimal)stat.get("salesAmount")).add(payAmount));
            }
            
            // 统计退款金额（从Refund表，按实际退款金额）
            for (Refund refund : refundList) {
                Long orderId = refund.getOrderId();
                Long sid = orderShopMap.getOrDefault(orderId, 0L);
                // 如果指定了shopId筛选，跳过不匹配的
                if (shopId != null && !shopId.equals(sid)) {
                    continue;
                }
                Map<String, Object> stat = getOrCreateShopStat(shopStats, sid, shopNameMap);
                BigDecimal refundAmount = refund.getAmount() != null ? refund.getAmount() : BigDecimal.ZERO;
                stat.put("refundAmount", ((BigDecimal)stat.get("refundAmount")).add(refundAmount));
            }
            
            // ========== 2. 统计线下收银（MemberCardTransaction表）==========
            LambdaQueryWrapper<MemberCardTransaction> txnWrapper = new LambdaQueryWrapper<>();
            txnWrapper.eq(MemberCardTransaction::getTransactionType, 2);  // 2=消费
            txnWrapper.like(MemberCardTransaction::getRemark, "收银");  // 只统计收银台交易
            txnWrapper.isNotNull(MemberCardTransaction::getShopId);  // 必须有店铺
            txnWrapper.gt(MemberCardTransaction::getShopId, 0);  // shopId > 0
            
            if (shopId != null) {
                txnWrapper.eq(MemberCardTransaction::getShopId, shopId);
            }
            if (startDate != null && !startDate.isEmpty()) {
                try {
                    java.time.LocalDateTime start = java.time.LocalDateTime.parse(startDate + " 00:00:00", 
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    txnWrapper.ge(MemberCardTransaction::getCreatedAt, start);
                } catch (Exception e) {
                    log.warn("解析开始日期失败: {}", startDate);
                }
            }
            if (endDate != null && !endDate.isEmpty()) {
                try {
                    java.time.LocalDateTime end = java.time.LocalDateTime.parse(endDate + " 23:59:59",
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    txnWrapper.le(MemberCardTransaction::getCreatedAt, end);
                } catch (Exception e) {
                    log.warn("解析结束日期失败: {}", endDate);
                }
            }
            
            List<MemberCardTransaction> txns = transactionMapper.selectList(txnWrapper);
            
            // 统计线下收银（计入订单数和销售额）
            for (MemberCardTransaction txn : txns) {
                Long sid = txn.getShopId();
                Map<String, Object> stat = getOrCreateShopStat(shopStats, sid, shopNameMap);
                
                stat.put("orderCount", (Integer)stat.get("orderCount") + 1);
                BigDecimal amount = txn.getAmount() != null ? txn.getAmount() : BigDecimal.ZERO;
                stat.put("salesAmount", ((BigDecimal)stat.get("salesAmount")).add(amount));
            }
            
            // 计算总收入（销售额 - 退款支出）
            for (Map<String, Object> stat : shopStats.values()) {
                BigDecimal salesAmount = (BigDecimal)stat.get("salesAmount");
                BigDecimal refundAmount = (BigDecimal)stat.get("refundAmount");
                stat.put("totalIncome", salesAmount.subtract(refundAmount));
            }
            
            // 计算汇总
            BigDecimal totalSalesAmount = BigDecimal.ZERO;
            BigDecimal totalRefundAmount = BigDecimal.ZERO;
            BigDecimal totalIncomeAmount = BigDecimal.ZERO;
            int totalOrders = 0;
            for (Map<String, Object> stat : shopStats.values()) {
                totalSalesAmount = totalSalesAmount.add((BigDecimal)stat.get("salesAmount"));
                totalRefundAmount = totalRefundAmount.add((BigDecimal)stat.get("refundAmount"));
                totalIncomeAmount = totalIncomeAmount.add((BigDecimal)stat.get("totalIncome"));
                totalOrders += (Integer)stat.get("orderCount");
            }
            
            Map<String, Object> data = new HashMap<>();
            data.put("shopList", new ArrayList<>(shopStats.values()));
            data.put("salesAmount", totalSalesAmount);
            data.put("refundAmount", totalRefundAmount);
            data.put("totalIncome", totalIncomeAmount);
            data.put("totalOrders", totalOrders);
            data.put("shopCount", shopStats.size());
            
            result.put("code", 200);
            result.put("data", data);
        } catch (Exception e) {
            log.error("查询店铺营业额报表失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取或创建店铺统计对象
     */
    private Map<String, Object> getOrCreateShopStat(Map<Long, Map<String, Object>> shopStats, Long shopId, Map<Long, String> shopNameMap) {
        return shopStats.computeIfAbsent(shopId, k -> {
            Map<String, Object> m = new HashMap<>();
            m.put("shopId", shopId);
            m.put("shopName", shopId == 0L ? "未分配店铺" : shopNameMap.getOrDefault(shopId, "店铺" + shopId));
            m.put("orderCount", 0);  // 订单数（净）
            m.put("salesAmount", BigDecimal.ZERO);  // 销售额
            m.put("refundAmount", BigDecimal.ZERO);  // 退款支出
            m.put("totalIncome", BigDecimal.ZERO);  // 总收入
            return m;
        });
    }

    /**
     * 获取店铺营业额统计（单个店铺详情）
     */
    @GetMapping("/shop-revenue/{shopId}")
    public Map<String, Object> getShopRevenueDetail(
            @PathVariable Long shopId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        log.info("查询店铺营业额详情: shopId={}", shopId);
        Map<String, Object> result = new HashMap<>();
        try {
            // 今日统计
            LocalDate today = LocalDate.now();
            LambdaQueryWrapper<Order> todayWrapper = new LambdaQueryWrapper<>();
            todayWrapper.eq(Order::getShopId, shopId)
                       .eq(Order::getPayStatus, 1)
                       .notIn(Order::getOrderStatus, 5, 6)
                       .ge(Order::getPayTime, today.atStartOfDay())
                       .lt(Order::getPayTime, today.plusDays(1).atStartOfDay());
            List<Order> todayOrders = orderMapper.selectList(todayWrapper);
            BigDecimal todayAmount = todayOrders.stream()
                .map(o -> o.getActualAmount() != null ? o.getActualAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            // 本月统计
            LocalDate monthStart = today.withDayOfMonth(1);
            LambdaQueryWrapper<Order> monthWrapper = new LambdaQueryWrapper<>();
            monthWrapper.eq(Order::getShopId, shopId)
                       .eq(Order::getPayStatus, 1)
                       .notIn(Order::getOrderStatus, 5, 6)
                       .ge(Order::getPayTime, monthStart.atStartOfDay())
                       .lt(Order::getPayTime, today.plusDays(1).atStartOfDay());
            List<Order> monthOrders = orderMapper.selectList(monthWrapper);
            BigDecimal monthAmount = monthOrders.stream()
                .map(o -> o.getActualAmount() != null ? o.getActualAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            // 总计统计
            LambdaQueryWrapper<Order> totalWrapper = new LambdaQueryWrapper<>();
            totalWrapper.eq(Order::getShopId, shopId)
                       .eq(Order::getPayStatus, 1)
                       .notIn(Order::getOrderStatus, 5, 6);
            List<Order> allOrders = orderMapper.selectList(totalWrapper);
            BigDecimal totalAmount = allOrders.stream()
                .map(o -> o.getActualAmount() != null ? o.getActualAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            Map<String, Object> data = new HashMap<>();
            data.put("shopId", shopId);
            data.put("todayAmount", todayAmount);
            data.put("todayOrders", todayOrders.size());
            data.put("monthAmount", monthAmount);
            data.put("monthOrders", monthOrders.size());
            data.put("totalAmount", totalAmount);
            data.put("totalOrders", allOrders.size());
            
            result.put("code", 200);
            result.put("data", data);
        } catch (Exception e) {
            log.error("查询店铺营业额详情失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 获取店铺退款统计（从Refund表，按退款完成时间统计）
     * 用于前端详情页显示正确的退款金额
     */
    @GetMapping("/shop-refund-stats/{shopId}")
    public Map<String, Object> getShopRefundStats(
            @PathVariable Long shopId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        log.info("查询店铺退款统计: shopId={}, startDate={}, endDate={}", shopId, startDate, endDate);
        Map<String, Object> result = new HashMap<>();
        try {
            // 查询该店铺的所有订单ID
            LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.eq(Order::getShopId, shopId);
            orderWrapper.select(Order::getId);
            List<Order> shopOrders = orderMapper.selectList(orderWrapper);
            Set<Long> orderIds = shopOrders.stream().map(Order::getId).collect(java.util.stream.Collectors.toSet());
            
            if (orderIds.isEmpty()) {
                result.put("code", 200);
                result.put("refundAmount", BigDecimal.ZERO);
                result.put("refundCount", 0);
                return result;
            }
            
            // 查询这些订单的退款记录
            LambdaQueryWrapper<Refund> refundWrapper = new LambdaQueryWrapper<>();
            refundWrapper.in(Refund::getOrderId, orderIds);
            refundWrapper.eq(Refund::getStatus, 4);  // 已完成的退款
            
            if (startDate != null && !startDate.isEmpty()) {
                try {
                    LocalDateTime start = LocalDateTime.parse(startDate + " 00:00:00", 
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    refundWrapper.ge(Refund::getRefundTime, start);
                } catch (Exception e) {
                    log.warn("解析退款开始日期失败: {}", startDate);
                }
            }
            if (endDate != null && !endDate.isEmpty()) {
                try {
                    LocalDateTime end = LocalDateTime.parse(endDate + " 23:59:59",
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    refundWrapper.le(Refund::getRefundTime, end);
                } catch (Exception e) {
                    log.warn("解析退款结束日期失败: {}", endDate);
                }
            }
            
            List<Refund> refunds = refundMapper.selectList(refundWrapper);
            
            // 统计退款金额
            BigDecimal totalRefundAmount = refunds.stream()
                .map(Refund::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            result.put("code", 200);
            result.put("refundAmount", totalRefundAmount);
            result.put("refundCount", refunds.size());
            
        } catch (Exception e) {
            log.error("查询店铺退款统计失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
}
