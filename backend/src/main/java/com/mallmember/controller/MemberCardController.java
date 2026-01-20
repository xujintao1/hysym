package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.entity.MemberCard;
import com.mallmember.entity.MemberCardRefundApplication;
import com.mallmember.entity.MemberCardTransaction;
import com.mallmember.entity.MemberUser;
import com.mallmember.entity.User;
import com.mallmember.entity.UserCoupon;
import com.mallmember.mapper.MemberCardMapper;
import com.mallmember.mapper.MemberUserMapper;
import com.mallmember.mapper.UserMapper;
import com.mallmember.service.MemberCardService;
import com.mallmember.service.MemberCardRefundApplicationService;
import com.mallmember.vo.RefundApplicationVO;
import com.mallmember.vo.TransactionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.net.URLEncoder;

import com.alibaba.excel.EasyExcel;
import com.mallmember.dto.TransactionExportDTO;
import com.mallmember.util.QRCodeUtil;
import com.google.zxing.WriterException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;

/**
 * 会员卡控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/member-card")
@CrossOrigin
public class MemberCardController {

    @Autowired
    private MemberCardService memberCardService;
    
    @Autowired
    private MemberCardMapper cardMapper;
    
    @Autowired
    private MemberCardMapper memberCardMapper;
    
    @Autowired
    private com.mallmember.mapper.MemberCardTransactionMapper transactionMapper;
    
    @Autowired
    private com.mallmember.mapper.MemberCardRefundApplicationMapper refundApplicationMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private MemberUserMapper memberUserMapper;
    
    @Autowired
    private MemberCardRefundApplicationService refundApplicationService;
    
    @Autowired
    private com.mallmember.mapper.UserCouponMapper userCouponMapper;
    
    @Autowired
    private com.mallmember.mapper.ShopMapper shopMapper;

    /**
     * 开通会员卡
     */
    @PostMapping("/open")
    public Map<String, Object> openCard(@RequestAttribute("userId") Long userId) {
        log.info("用户{}请求开通会员卡", userId);
        Map<String, Object> result = new HashMap<>();
        try {
            MemberCard card = memberCardService.openCard(userId);
            result.put("code", 200);
            result.put("message", "开卡成功");
            result.put("data", card);
        } catch (Exception e) {
            log.error("开卡失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 查询会员卡信息
     */
    @GetMapping("/info")
    public Map<String, Object> getCardInfo(@RequestAttribute("userId") Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            MemberCard card = memberCardService.getCardByUserId(userId);
            result.put("code", 200);
            result.put("data", card);
        } catch (Exception e) {
            log.error("查询会员卡失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 生成付款码二维码
     * 返回二维码图片（PNG格式）
     * 注意：该接口通过URL参数传递token，不使用Header中的JWT
     */
    @GetMapping(value = "/qrcode", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] generatePaymentQRCode(@RequestParam(value = "token", required = false) String token) {
        try {
            // 从token中提取userId（这里暂时使用简化方案，直接从小程序传递userId）
            // TODO: 如果需要更安全，可以解析JWT token获取userId
            
            // 暂时从URL参数获取userId（前端需要传递）
            // 或者解析token获取userId
            Long userId = 24L; // 临时测试用，实际应从token解析
            
            // 获取会员卡信息
            MemberCard card = memberCardService.getCardByUserId(userId);
            if (card == null) {
                throw new RuntimeException("会员卡不存在");
            }
            
            // 生成付款码内容（卡号_时间戳）
            String qrcodeData = card.getCardNo() + "_" + System.currentTimeMillis();
            log.info("生成付款码二维码: userId={}, qrcodeData={}", userId, qrcodeData);
            
            // 使用ZXing生成真实二维码
            return QRCodeUtil.generateQRCodeImage(qrcodeData, 500, 500);
            
        } catch (WriterException | IOException e) {
            log.error("生成二维码失败", e);
            throw new RuntimeException("生成二维码失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取我的会员卡信息（用于买单页面显示余额）
     */
    @GetMapping("/my")
    public Map<String, Object> getMyCard(@RequestAttribute(value = "userId", required = false) Long userId) {
        log.info("📥 获取我的会员卡信息，userId={}", userId);
        Map<String, Object> result = new HashMap<>();
        try {
            if (userId == null) {
                result.put("code", 401);
                result.put("message", "用户未登录");
                result.put("data", null);
                return result;
            }
            
            MemberCard card = memberCardService.getCardByUserId(userId);
            Map<String, Object> data = new HashMap<>();
            
            if (card != null) {
                data.put("cardId", card.getId());
                data.put("cardNo", card.getCardNo());
                data.put("balance", card.getBalance() != null ? card.getBalance() : BigDecimal.ZERO);
                data.put("status", card.getStatus());
                data.put("hasCard", true);
            } else {
                data.put("cardId", null);
                data.put("cardNo", null);
                data.put("balance", BigDecimal.ZERO);
                data.put("status", 0);
                data.put("hasCard", false);
            }
            
            result.put("code", 200);
            result.put("message", "操作成功");
            result.put("data", data);
            log.info("✅ 会员卡信息查询成功，userId={}，balance={}", userId, data.get("balance"));
        } catch (Exception e) {
            log.error("❌ 获取会员卡失败，userId={}，错误：{}", userId, e.getMessage(), e);
            result.put("code", 500);
            result.put("message", e.getMessage() != null ? e.getMessage() : "获取会员卡失败");
            result.put("data", null);
        }
        return result;
    }

    /**
     * 检查是否已开卡
     */
    @GetMapping("/check")
    public Map<String, Object> checkCard(@RequestAttribute(value = "userId", required = false) Long userId) {
        log.info("📥 检查会员卡开卡状态，userId={}", userId);
        Map<String, Object> result = new HashMap<>();
        try {
            // 检查userId是否存在
            if (userId == null) {
                log.warn("⚠️ 检查会员卡失败：userId为空");
                result.put("code", 401);
                result.put("message", "用户未登录");
                result.put("data", null);
                return result;
            }
            
            boolean hasCard = memberCardService.hasCard(userId);
            log.info("✅ 会员卡检查完成，userId={}，hasCard={}", userId, hasCard);
            
            // 使用HashMap替代Map.of()以避免不可变Map问题
            Map<String, Object> data = new HashMap<>();
            data.put("hasCard", hasCard);
            
            result.put("code", 200);
            result.put("message", "操作成功");
            result.put("data", data);
        } catch (Exception e) {
            log.error("❌ 检查会员卡失败，userId={}，错误：{}", userId, e.getMessage(), e);
            result.put("code", 500);
            result.put("message", e.getMessage() != null ? e.getMessage() : "检查会员卡状态失败");
            result.put("data", null);
        }
        return result;
    }

    /**
     * 充值
     */
    @PostMapping("/recharge")
    public Map<String, Object> recharge(@RequestAttribute("userId") Long userId,
                                        @RequestBody Map<String, Object> request) {
        log.info("用户{}充值，参数：{}", userId, request);
        Map<String, Object> result = new HashMap<>();
        try {
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String transactionNo = (String) request.get("transactionNo");
            String remark = (String) request.get("remark");
            
            memberCardService.recharge(userId, amount, transactionNo, remark);
            result.put("code", 200);
            result.put("message", "充值成功");
        } catch (Exception e) {
            log.error("充值失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 消费（扣款）
     */
    @PostMapping("/consume")
    public Map<String, Object> consume(@RequestAttribute("userId") Long userId,
                                       @RequestBody Map<String, Object> request) {
        log.info("用户{}消费，参数：{}", userId, request);
        Map<String, Object> result = new HashMap<>();
        try {
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            Long orderId = request.get("orderId") != null ? 
                Long.parseLong(request.get("orderId").toString()) : null;
            String remark = (String) request.get("remark");
            
            String transactionNo = memberCardService.consume(userId, amount, orderId, remark);
            result.put("code", 200);
            result.put("message", "支付成功");
            result.put("data", Map.of("transactionNo", transactionNo));
        } catch (Exception e) {
            log.error("消费失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 查询余额
     */
    @GetMapping("/balance")
    public Map<String, Object> getBalance(@RequestAttribute("userId") Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            BigDecimal balance = memberCardService.getBalance(userId);
            result.put("code", 200);
            result.put("data", Map.of("balance", balance));
        } catch (Exception e) {
            log.error("查询余额失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 查询交易记录
     */
    @GetMapping("/transactions")
    public Map<String, Object> getTransactions(@RequestAttribute("userId") Long userId,
                                               @RequestParam(defaultValue = "1") Integer page,
                                               @RequestParam(defaultValue = "20") Integer size,
                                               @RequestParam(required = false) Integer transactionType) {
        Map<String, Object> result = new HashMap<>();
        try {
            Page<MemberCardTransaction> transactions = 
                memberCardService.getTransactions(userId, page, size, transactionType);
            result.put("code", 200);
            result.put("data", transactions);
        } catch (Exception e) {
            log.error("查询交易记录失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 查询最近交易记录
     */
    @GetMapping("/recent-transactions")
    public Map<String, Object> getRecentTransactions(@RequestAttribute("userId") Long userId,
                                                     @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<MemberCardTransaction> transactions = 
                memberCardService.getRecentTransactions(userId, limit);
            result.put("code", 200);
            result.put("data", transactions);
        } catch (Exception e) {
            log.error("查询最近交易记录失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 检查余额是否充足
     */
    @PostMapping("/check-balance")
    public Map<String, Object> checkBalance(@RequestAttribute("userId") Long userId,
                                           @RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            boolean sufficient = memberCardService.checkBalance(userId, amount);
            
            result.put("code", 200);
            result.put("data", Map.of(
                "sufficient", sufficient,
                "balance", memberCardService.getBalance(userId)
            ));
        } catch (Exception e) {
            log.error("检查余额失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 获取会员卡统计信息（用户端）
     */
    @GetMapping("/statistics")
    public Map<String, Object> getStatistics(@RequestAttribute("userId") Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> statistics = memberCardService.getStatistics(userId);
            result.put("code", 200);
            result.put("data", statistics);
        } catch (Exception e) {
            log.error("获取统计信息失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 后台管理：获取会员卡全局统计数据
     */
    @GetMapping("/admin/statistics")
    public Map<String, Object> getAdminStatistics() {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // 会员卡总数
            long totalCount = memberCardMapper.selectCount(null);
            stats.put("totalCount", totalCount);
            
            // 正常卡数（状态=1）
            LambdaQueryWrapper<MemberCard> normalWrapper = new LambdaQueryWrapper<>();
            normalWrapper.eq(MemberCard::getStatus, 1);
            long normalCount = memberCardMapper.selectCount(normalWrapper);
            stats.put("normalCount", normalCount);
            
            // 冻结卡数（状态=2）
            LambdaQueryWrapper<MemberCard> frozenWrapper = new LambdaQueryWrapper<>();
            frozenWrapper.eq(MemberCard::getStatus, 2);
            long frozenCount = memberCardMapper.selectCount(frozenWrapper);
            stats.put("frozenCount", frozenCount);
            
            // 总余额
            List<MemberCard> allCards = memberCardMapper.selectList(null);
            BigDecimal totalBalance = allCards.stream()
                .map(card -> card.getBalance() != null ? card.getBalance() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.put("totalBalance", totalBalance);
            
            // 今日新开卡数
            LocalDate today = LocalDate.now();
            LambdaQueryWrapper<MemberCard> todayWrapper = new LambdaQueryWrapper<>();
            todayWrapper.ge(MemberCard::getOpenedAt, today.atStartOfDay());
            long todayNewCount = memberCardMapper.selectCount(todayWrapper);
            stats.put("todayNewCount", todayNewCount);
            
            result.put("code", 200);
            result.put("data", stats);
        } catch (Exception e) {
            log.error("获取会员卡全局统计失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 申请退款（小程序端）
     */
    @PostMapping("/refund-apply")
    public Map<String, Object> refundApply(@RequestAttribute("userId") Long userId,
                                          @RequestBody Map<String, Object> request) {
        log.info("用户{}申请退款，参数：{}", userId, request);
        Map<String, Object> result = new HashMap<>();
        try {
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String reason = (String) request.get("remark");
            
            // 创建退款申请（不直接退款）
            refundApplicationService.createRefundApplication(userId, amount, reason);
            
            result.put("code", 200);
            result.put("message", "退款申请已提交，等待审核");
        } catch (Exception e) {
            log.error("退款申请失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 后台管理：查询会员卡列表（分页）
     */
    @GetMapping("/list")
    public Map<String, Object> getCardList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String cardNo,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            Page<MemberCard> pageParam = new Page<>(page, size);
            LambdaQueryWrapper<MemberCard> wrapper = new LambdaQueryWrapper<>();
            
            if (userId != null) {
                wrapper.eq(MemberCard::getUserId, userId);
            }
            if (cardNo != null && !cardNo.isEmpty()) {
                wrapper.like(MemberCard::getCardNo, cardNo);
            }
            if (status != null) {
                wrapper.eq(MemberCard::getStatus, status);
            }
            
            // 如果有手机号筛选，先查用户ID
            if (phone != null && !phone.isEmpty()) {
                LambdaQueryWrapper<MemberUser> userWrapper = new LambdaQueryWrapper<>();
                userWrapper.like(MemberUser::getPhone, phone);
                List<MemberUser> users = memberUserMapper.selectList(userWrapper);
                if (!users.isEmpty()) {
                    List<Long> userIds = users.stream().map(MemberUser::getId).collect(Collectors.toList());
                    wrapper.in(MemberCard::getUserId, userIds);
                } else {
                    wrapper.eq(MemberCard::getId, -1); // 没有匹配结果
                }
            }
            
            wrapper.orderByDesc(MemberCard::getCreatedAt);
            
            Page<MemberCard> cardPage = memberCardMapper.selectPage(pageParam, wrapper);
            
            // 关联查询用户信息（昵称、手机号）
            List<Map<String, Object>> records = new ArrayList<>();
            for (MemberCard card : cardPage.getRecords()) {
                Map<String, Object> cardInfo = new HashMap<>();
                cardInfo.put("id", card.getId());
                cardInfo.put("userId", card.getUserId());
                cardInfo.put("cardNo", card.getCardNo());
                cardInfo.put("cardType", card.getCardType());
                cardInfo.put("status", card.getStatus());
                cardInfo.put("balance", card.getBalance());
                cardInfo.put("totalRecharge", card.getTotalRecharge());
                cardInfo.put("totalConsumption", card.getTotalConsumption());
                cardInfo.put("openedAt", card.getOpenedAt());
                cardInfo.put("createdAt", card.getCreatedAt());
                
                // 查询用户信息
                MemberUser memberUser = memberUserMapper.selectById(card.getUserId());
                if (memberUser != null) {
                    cardInfo.put("nickname", memberUser.getNickname());
                    cardInfo.put("phone", memberUser.getPhone());
                    cardInfo.put("userName", memberUser.getNickname()); // 兼容字段
                } else {
                    cardInfo.put("nickname", null);
                    cardInfo.put("phone", null);
                }
                records.add(cardInfo);
            }
            
            Map<String, Object> pageData = new HashMap<>();
            pageData.put("records", records);
            pageData.put("total", cardPage.getTotal());
            pageData.put("size", cardPage.getSize());
            pageData.put("current", cardPage.getCurrent());
            pageData.put("pages", cardPage.getPages());
            
            result.put("code", 200);
            result.put("data", pageData);
        } catch (Exception e) {
            log.error("查询会员卡列表失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 后台管理：导出会员卡列表
     */
    @GetMapping("/admin/export")
    public void exportCards(
            HttpServletResponse response,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String cardNo,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("会员卡列表_" + System.currentTimeMillis(), "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            
            // 查询数据
            LambdaQueryWrapper<MemberCard> wrapper = new LambdaQueryWrapper<>();
            if (userId != null) {
                wrapper.eq(MemberCard::getUserId, userId);
            }
            if (cardNo != null && !cardNo.isEmpty()) {
                wrapper.like(MemberCard::getCardNo, cardNo);
            }
            if (status != null) {
                wrapper.eq(MemberCard::getStatus, status);
            }
            
            // 如果有手机号筛选，先查用户ID
            if (phone != null && !phone.isEmpty()) {
                LambdaQueryWrapper<MemberUser> userWrapper = new LambdaQueryWrapper<>();
                userWrapper.like(MemberUser::getPhone, phone);
                List<MemberUser> users = memberUserMapper.selectList(userWrapper);
                if (!users.isEmpty()) {
                    List<Long> userIds = users.stream().map(MemberUser::getId).collect(Collectors.toList());
                    wrapper.in(MemberCard::getUserId, userIds);
                } else {
                    wrapper.eq(MemberCard::getId, -1); // 没有匹配结果
                }
            }
            
            wrapper.orderByDesc(MemberCard::getCreatedAt);
            List<MemberCard> cards = memberCardMapper.selectList(wrapper);
            
            // 构建导出数据
            List<Map<String, Object>> exportData = new ArrayList<>();
            for (MemberCard card : cards) {
                Map<String, Object> row = new HashMap<>();
                row.put("卡号", card.getCardNo());
                row.put("卡类型", card.getCardType() == 1 ? "电子卡" : "实体卡");
                row.put("状态", card.getStatus() == 1 ? "正常" : (card.getStatus() == 2 ? "冻结" : "已注销"));
                row.put("余额", card.getBalance());
                row.put("累计充值", card.getTotalRecharge());
                row.put("累计消费", card.getTotalConsumption());
                row.put("开卡时间", card.getOpenedAt() != null ? card.getOpenedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
                
                // 查询用户信息
                MemberUser memberUser = memberUserMapper.selectById(card.getUserId());
                if (memberUser != null) {
                    row.put("用户ID", card.getUserId());
                    row.put("用户名", memberUser.getNickname());
                    row.put("手机号", memberUser.getPhone());
                } else {
                    row.put("用户ID", card.getUserId());
                    row.put("用户名", "");
                    row.put("手机号", "");
                }
                exportData.add(row);
            }
            
            // 使用EasyExcel导出（简单方式）
            List<List<String>> head = new ArrayList<>();
            head.add(List.of("用户ID"));
            head.add(List.of("用户名"));
            head.add(List.of("手机号"));
            head.add(List.of("卡号"));
            head.add(List.of("状态"));
            head.add(List.of("余额"));
            head.add(List.of("累计充值"));
            head.add(List.of("累计消费"));
            head.add(List.of("开卡时间"));
            
            List<List<Object>> data = new ArrayList<>();
            for (Map<String, Object> row : exportData) {
                List<Object> rowData = new ArrayList<>();
                rowData.add(row.get("用户ID"));
                rowData.add(row.get("用户名"));
                rowData.add(row.get("手机号"));
                rowData.add(row.get("卡号"));
                rowData.add(row.get("状态"));
                rowData.add(row.get("余额"));
                rowData.add(row.get("累计充值"));
                rowData.add(row.get("累计消费"));
                rowData.add(row.get("开卡时间"));
                data.add(rowData);
            }
            
            EasyExcel.write(response.getOutputStream())
                    .head(head)
                    .sheet("会员卡列表")
                    .doWrite(data);
                    
        } catch (Exception e) {
            log.error("导出会员卡列表失败", e);
            try {
                response.reset();
                response.setContentType("application/json");
                response.setCharacterEncoding("utf-8");
                response.getWriter().println("{\"code\":500,\"message\":\"导出失败：" + e.getMessage() + "\"}");
            } catch (IOException ex) {
                log.error("写入错误响应失败", ex);
            }
        }
    }
    
    /**
     * 管理员新增会员卡
     */
    @PostMapping
    public Map<String, Object> createCard(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long userId = Long.parseLong(request.get("userId").toString());
            Integer cardType = request.get("cardType") != null ? 
                Integer.parseInt(request.get("cardType").toString()) : 1;
            BigDecimal balance = request.get("balance") != null ? 
                new BigDecimal(request.get("balance").toString()) : BigDecimal.ZERO;
            Integer status = request.get("status") != null ? 
                Integer.parseInt(request.get("status").toString()) : 1;
            String remark = (String) request.get("remark");
            
            // 检查用户是否存在
            User user = userMapper.selectById(userId);
            if (user == null) {
                result.put("code", 404);
                result.put("message", "用户不存在");
                return result;
            }
            
            // 检查是否已有会员卡
            LambdaQueryWrapper<MemberCard> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MemberCard::getUserId, userId);
            if (memberCardMapper.selectCount(wrapper) > 0) {
                result.put("code", 400);
                result.put("message", "该用户已有会员卡");
                return result;
            }
            
            // 创建会员卡
            MemberCard card = new MemberCard();
            card.setUserId(userId);
            card.setCardNo(generateCardNo());
            card.setCardType(cardType);
            card.setBalance(balance);
            card.setTotalRecharge(balance);
            card.setTotalConsumption(BigDecimal.ZERO);
            card.setStatus(status);
            card.setOpenedAt(LocalDateTime.now());
            card.setCreatedAt(LocalDateTime.now());
            card.setUpdatedAt(LocalDateTime.now());
            
            memberCardMapper.insert(card);
            
            // 同步更新member_user表
            MemberUser memberUser = memberUserMapper.selectById(userId);
            if (memberUser != null) {
                memberUser.setHasCard(1);
                memberUser.setCardNo(card.getCardNo());
                memberUserMapper.updateById(memberUser);
                log.info("同步更新用户{}的会员卡状态", userId);
            }
            
            // 如果有初始余额，创建充值记录
            if (balance.compareTo(BigDecimal.ZERO) > 0) {
                MemberCardTransaction transaction = new MemberCardTransaction();
                transaction.setUserId(userId);
                transaction.setCardId(card.getId());
                transaction.setTransactionNo("INIT" + System.currentTimeMillis());
                transaction.setTransactionType(1); // 充值
                transaction.setAmount(balance);
                transaction.setBalanceBefore(BigDecimal.ZERO);
                transaction.setBalanceAfter(balance);
                transaction.setPaymentMethod("管理员开卡");
                transaction.setRemark(remark != null ? remark : "管理员开卡初始余额");
                transaction.setCreatedAt(LocalDateTime.now());
                transactionMapper.insert(transaction);
            }
            
            result.put("code", 200);
            result.put("message", "创建成功");
            result.put("data", card);
            log.info("管理员创建会员卡成功：userId={}, cardNo={}", userId, card.getCardNo());
        } catch (Exception e) {
            log.error("创建会员卡失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 管理员编辑会员卡
     */
    @PutMapping("/{id}")
    public Map<String, Object> updateCard(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            MemberCard card = memberCardMapper.selectById(id);
            if (card == null) {
                result.put("code", 404);
                result.put("message", "会员卡不存在");
                return result;
            }
            
            // 更新可编辑字段
            if (request.get("cardType") != null) {
                card.setCardType(Integer.parseInt(request.get("cardType").toString()));
            }
            if (request.get("status") != null) {
                card.setStatus(Integer.parseInt(request.get("status").toString()));
            }
            if (request.containsKey("remark")) {
                // remark字段暂不在实体中，可以扩展
            }
            card.setUpdatedAt(LocalDateTime.now());
            
            memberCardMapper.updateById(card);
            
            result.put("code", 200);
            result.put("message", "更新成功");
            result.put("data", card);
        } catch (Exception e) {
            log.error("更新会员卡失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 管理员删除会员卡
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteCard(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            MemberCard card = memberCardMapper.selectById(id);
            if (card == null) {
                result.put("code", 404);
                result.put("message", "会员卡不存在");
                return result;
            }
            
            // 检查余额，有余额不允许删除
            if (card.getBalance() != null && card.getBalance().compareTo(BigDecimal.ZERO) > 0) {
                result.put("code", 400);
                result.put("message", "会员卡余额不为零，无法删除");
                return result;
            }
            
            // 删除会员卡
            memberCardMapper.deleteById(id);
            
            // 同步更新member_user表
            MemberUser user = memberUserMapper.selectById(card.getUserId());
            if (user != null) {
                user.setHasCard(0);
                user.setCardNo(null);
                memberUserMapper.updateById(user);
                log.info("同步更新用户{}的会员卡状态", card.getUserId());
            }
            
            result.put("code", 200);
            result.put("message", "删除成功");
            log.info("删除会员卡成功：id={}", id);
        } catch (Exception e) {
            log.error("删除会员卡失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 管理员批量删除会员卡
     */
    @DeleteMapping("/batch")
    public Map<String, Object> batchDeleteCards(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            @SuppressWarnings("unchecked")
            List<Object> idsObj = (List<Object>) request.get("ids");
            if (idsObj == null || idsObj.isEmpty()) {
                result.put("code", 400);
                result.put("message", "请选择要删除的会员卡");
                return result;
            }
            
            // 将Object转换为Long，兼容Integer和Long类型
            List<Long> ids = idsObj.stream()
                .map(obj -> {
                    if (obj instanceof Number) {
                        return ((Number) obj).longValue();
                    }
                    return Long.parseLong(obj.toString());
                })
                .collect(Collectors.toList());
            
            int successCount = 0;
            int failCount = 0;
            
            for (Long id : ids) {
                MemberCard card = memberCardMapper.selectById(id);
                if (card != null) {
                    if (card.getBalance() == null || card.getBalance().compareTo(BigDecimal.ZERO) == 0) {
                        // 删除会员卡
                        memberCardMapper.deleteById(id);
                        
                        // 同步更新member_user表
                        MemberUser user = memberUserMapper.selectById(card.getUserId());
                        if (user != null) {
                            user.setHasCard(0);
                            user.setCardNo(null);
                            memberUserMapper.updateById(user);
                        }
                        
                        successCount++;
                    } else {
                        failCount++;
                    }
                }
            }
            
            result.put("code", 200);
            result.put("message", String.format("成功删除%d张，%d张因有余额无法删除", successCount, failCount));
        } catch (Exception e) {
            log.error("批量删除会员卡失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 管理员手动充值
     */
    @PostMapping("/admin/recharge")
    public Map<String, Object> adminRecharge(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long userId = Long.parseLong(request.get("userId").toString());
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String paymentMethod = (String) request.get("paymentMethod");
            String remark = (String) request.get("remark");
            
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                result.put("code", 400);
                result.put("message", "充值金额必须大于0");
                return result;
            }
            
            // 查询会员卡
            LambdaQueryWrapper<MemberCard> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MemberCard::getUserId, userId);
            MemberCard card = memberCardMapper.selectOne(wrapper);
            
            if (card == null) {
                result.put("code", 404);
                result.put("message", "用户没有会员卡");
                return result;
            }
            
            if (card.getStatus() != 1) {
                result.put("code", 400);
                result.put("message", "会员卡状态异常，无法充值");
                return result;
            }
            
            // 记录充值前余额
            BigDecimal balanceBefore = card.getBalance();
            
            // 更新余额
            card.setBalance(card.getBalance().add(amount));
            card.setTotalRecharge(card.getTotalRecharge().add(amount));
            card.setUpdatedAt(LocalDateTime.now());
            memberCardMapper.updateById(card);
            
            // 创建交易记录
            MemberCardTransaction transaction = new MemberCardTransaction();
            transaction.setUserId(userId);
            transaction.setCardId(card.getId());
            transaction.setTransactionNo("ADMIN" + System.currentTimeMillis());
            transaction.setTransactionType(1); // 充值
            transaction.setAmount(amount);
            transaction.setBalanceBefore(balanceBefore);
            transaction.setBalanceAfter(card.getBalance());
            transaction.setPaymentMethod(paymentMethod != null ? paymentMethod : "管理员充值");
            transaction.setRemark(remark != null ? remark : "管理员手动充值");
            transaction.setCreatedAt(LocalDateTime.now());
            transactionMapper.insert(transaction);
            
            result.put("code", 200);
            result.put("message", "充值成功");
            result.put("data", Map.of(
                "balanceBefore", balanceBefore,
                "balanceAfter", card.getBalance(),
                "amount", amount
            ));
            log.info("管理员充值成功：userId={}, amount={}", userId, amount);
        } catch (Exception e) {
            log.error("管理员充值失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 生成会员卡号
     */
    private String generateCardNo() {
        return "MC" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) 
               + String.format("%06d", (int)(Math.random() * 1000000));
    }
    
    /**
     * 冻结会员卡
     */
    @PutMapping("/{id}/freeze")
    public Map<String, Object> freezeCard(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            MemberCard card = memberCardMapper.selectById(id);
            if (card == null) {
                result.put("code", 404);
                result.put("message", "会员卡不存在");
                return result;
            }
            
            card.setStatus(2); // 冻结
            memberCardMapper.updateById(card);
            
            result.put("code", 200);
            result.put("message", "冻结成功");
        } catch (Exception e) {
            log.error("冻结会员卡失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 解冻会员卡
     */
    @PutMapping("/{id}/unfreeze")
    public Map<String, Object> unfreezeCard(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            MemberCard card = memberCardMapper.selectById(id);
            if (card == null) {
                result.put("code", 404);
                result.put("message", "会员卡不存在");
                return result;
            }
            
            card.setStatus(1); // 正常
            memberCardMapper.updateById(card);
            
            result.put("code", 200);
            result.put("message", "解冻成功");
        } catch (Exception e) {
            log.error("解冻会员卡失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 后台管理：查询退款申请列表（分页）
     */
    @GetMapping("/refund-applications")
    public Map<String, Object> getRefundApplications(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Page<RefundApplicationVO> pageData = refundApplicationService.getRefundApplicationPage(page, size, status, userId);
            result.put("code", 200);
            result.put("data", pageData);
        } catch (Exception e) {
            log.error("查询退款申请列表失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 后台管理：审核退款申请
     */
    @PutMapping("/refund-application/{id}/audit")
    public Map<String, Object> auditRefundApplication(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request,
            @RequestAttribute(value = "userId", required = false) Long adminUserId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Integer status = (Integer) request.get("status"); // 1-通过，2-拒绝
            String processRemark = (String) request.get("processRemark");
            Long processBy = adminUserId != null ? adminUserId : 1L; // 默认管理员ID为1
            
            refundApplicationService.auditRefundApplication(id, status, processRemark, processBy);
            
            result.put("code", 200);
            result.put("message", status == 1 ? "审核通过，退款成功" : "已拒绝退款申请");
        } catch (Exception e) {
            log.error("审核退款申请失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 后台管理：删除退款申请（仅允许删除已拒绝的申请）
     */
    @DeleteMapping("/refund-application/{id}")
    public Map<String, Object> deleteRefundApplication(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 查询申请记录
            MemberCardRefundApplication application = refundApplicationMapper.selectById(id);
            if (application == null) {
                result.put("code", 404);
                result.put("message", "退款申请不存在");
                return result;
            }
            
            // 只允许删除已拒绝的申请（status=2）
            if (application.getStatus() != 2) {
                result.put("code", 400);
                result.put("message", "只能删除已拒绝的退款申请");
                return result;
            }
            
            // 执行删除
            refundApplicationMapper.deleteById(id);
            
            result.put("code", 200);
            result.put("message", "删除成功");
            log.info("删除退款申请成功，申请ID：{}", id);
        } catch (Exception e) {
            log.error("删除退款申请失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 后台管理：获取退款申请统计
     */
    @GetMapping("/refund-statistics")
    public Map<String, Object> getRefundStatistics() {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> statistics = refundApplicationService.getRefundStatistics();
            result.put("code", 200);
            result.put("data", statistics);
        } catch (Exception e) {
            log.error("获取退款统计失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取退款申请统计数据（新接口，匹配前端）
     */
    @GetMapping("/refund-applications/statistics")
    public Map<String, Object> getRefundApplicationStatistics() {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> statistics = refundApplicationService.getRefundStatistics();
            result.put("code", 200);
            result.put("data", statistics);
        } catch (Exception e) {
            log.error("获取退款申请统计失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 后台管理：查询所有交易记录（分页）
     */
    @GetMapping("/admin/transactions")
    public Map<String, Object> getAdminTransactions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long shopId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String cardNo,
            @RequestParam(required = false) Integer transactionType,
            @RequestParam(required = false) String paymentMethod,
            @RequestParam(required = false) String remarkKeyword,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        Map<String, Object> result = new HashMap<>();
        try {
            Page<MemberCardTransaction> pageData = memberCardService.getAdminTransactions(
                page, size, shopId, userId, cardNo, transactionType, paymentMethod, remarkKeyword, startTime, endTime);
            
            // 转换为VO并补充用户名和卡号
            List<TransactionVO> voList = pageData.getRecords().stream().map(t -> {
                TransactionVO vo = new TransactionVO();
                BeanUtils.copyProperties(t, vo);
                
                // 确保交易类型字段有值
                if (vo.getTransactionType() == null) {
                    vo.setTransactionType(1);  // 默认设置为充值
                }
                
                // 设置交易说明（如果remark为空，则根据交易类型生成默认说明）
                if (vo.getRemark() == null || vo.getRemark().trim().isEmpty()) {
                    String defaultRemark = getDefaultRemark(vo.getTransactionType(), t.getPaymentMethod());
                    vo.setRemark(defaultRemark);
                }
                
                // 查询用户名
                if (t.getUserId() != null) {
                    User user = userMapper.selectById(t.getUserId());
                    vo.setUserName(user != null ? user.getNickname() : null);
                }
                
                // 查询卡号
                if (t.getCardId() != null) {
                    MemberCard card = memberCardMapper.selectById(t.getCardId());
                    vo.setCardNumber(card != null ? card.getCardNo() : null);
                }
                
                // 查询店铺信息（包括已删除的店铺，用于历史交易记录关联）
                if (t.getShopId() != null) {
                    com.mallmember.entity.Shop shop = shopMapper.selectByIdIncludeDeleted(t.getShopId());
                    if (shop != null) {
                        vo.setShopName(shop.getShopName());
                        vo.setShopLocation(shop.getLocation());
                        vo.setShopAddress(shop.getAddress());
                        vo.setFloor(shop.getFloor());
                        vo.setShopId(shop.getId());
                    }
                }
                
                return vo;
            }).collect(Collectors.toList());
            
            // 构造新的Page对象
            Page<TransactionVO> voPage = new Page<>(pageData.getCurrent(), pageData.getSize(), pageData.getTotal());
            voPage.setRecords(voList);
            
            result.put("code", 200);
            result.put("data", voPage);
        } catch (Exception e) {
            log.error("查询交易记录失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 后台管理：查询所有充值记录（分页）
     */
    @GetMapping("/admin/recharge-records")
    public Map<String, Object> getAdminRechargeRecords(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status) {
        Map<String, Object> result = new HashMap<>();
        try {
            Page<MemberCardTransaction> pageData = memberCardService.getAdminRechargeRecords(page, size, userId, status);
            
            // 转换为VO并补充用户名和卡号
            List<TransactionVO> voList = pageData.getRecords().stream().map(t -> {
                TransactionVO vo = new TransactionVO();
                BeanUtils.copyProperties(t, vo);
                
                // 设置充值状态：已入库的充值记录都是成功的（1-支付成功）
                vo.setStatus(1);
                
                // 确保交易类型字段有值（充值记录都是类型1）
                if (vo.getTransactionType() == null) {
                    vo.setTransactionType(1);  // 1-充值
                }
                
                // 设置交易说明（如果remark为空，则根据交易类型生成默认说明）
                if (vo.getRemark() == null || vo.getRemark().trim().isEmpty()) {
                    String defaultRemark = getDefaultRemark(vo.getTransactionType(), t.getPaymentMethod());
                    vo.setRemark(defaultRemark);
                }
                
                // 查询用户名
                if (t.getUserId() != null) {
                    User user = userMapper.selectById(t.getUserId());
                    vo.setUserName(user != null ? user.getNickname() : null);
                }
                
                // 查询卡号
                if (t.getCardId() != null) {
                    MemberCard card = memberCardMapper.selectById(t.getCardId());
                    vo.setCardNumber(card != null ? card.getCardNo() : null);
                }
                
                return vo;
            }).collect(Collectors.toList());
            
            // 构造新的Page对象
            Page<TransactionVO> voPage = new Page<>(pageData.getCurrent(), pageData.getSize(), pageData.getTotal());
            voPage.setRecords(voList);
            
            result.put("code", 200);
            result.put("data", voPage);
        } catch (Exception e) {
            log.error("查询充值记录失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取单条交易记录详情
     */
    @GetMapping("/transactions/{id}")
    public Map<String, Object> getTransactionDetail(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            MemberCardTransaction transaction = transactionMapper.selectById(id);
            if (transaction == null) {
                result.put("code", 404);
                result.put("message", "交易记录不存在");
                return result;
            }
            
            // 构建返回VO（包含补充信息）
            Map<String, Object> transactionVO = new HashMap<>();
            transactionVO.put("id", transaction.getId());
            transactionVO.put("cardId", transaction.getCardId());
            transactionVO.put("userId", transaction.getUserId());
            transactionVO.put("transactionNo", transaction.getTransactionNo());
            transactionVO.put("transactionType", transaction.getTransactionType());
            transactionVO.put("amount", transaction.getAmount());
            transactionVO.put("balanceBefore", transaction.getBalanceBefore());
            transactionVO.put("balanceAfter", transaction.getBalanceAfter());
            transactionVO.put("orderId", transaction.getOrderId());
            transactionVO.put("paymentMethod", transaction.getPaymentMethod());
            transactionVO.put("remark", transaction.getRemark());
            transactionVO.put("createdAt", transaction.getCreatedAt());
            
            // 补充用户信息
            if (transaction.getUserId() != null) {
                User user = userMapper.selectById(transaction.getUserId());
                if (user != null) {
                    transactionVO.put("userName", user.getNickname());
                }
            }
            
            // 补充会员卡信息
            if (transaction.getCardId() != null) {
                MemberCard card = cardMapper.selectById(transaction.getCardId());
                if (card != null) {
                    transactionVO.put("cardNumber", card.getCardNo());
                }
            }
            
            // 补充店铺信息
            if (transaction.getShopId() != null) {
                com.mallmember.entity.Shop shop = shopMapper.selectById(transaction.getShopId());
                if (shop != null) {
                    transactionVO.put("shopId", shop.getId());
                    transactionVO.put("shopName", shop.getShopName());
                    transactionVO.put("shopLocation", shop.getLocation());
                    transactionVO.put("shopAddress", shop.getAddress());
                    transactionVO.put("floor", shop.getFloor());
                }
            }
            
            result.put("code", 200);
            result.put("data", transactionVO);
            result.put("message", "查询成功");
        } catch (Exception e) {
            log.error("获取交易详情失败", e);
            result.put("code", 500);
            result.put("message", "获取交易详情失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 获取退款申请详情
     */
    @GetMapping("/refund-applications/{id}")
    public Map<String, Object> getRefundApplicationDetail(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            MemberCardRefundApplication application = refundApplicationMapper.selectById(id);
            if (application == null) {
                result.put("code", 404);
                result.put("message", "退款申请不存在");
                return result;
            }
            
            // 构建返回VO（包含补充信息）
            Map<String, Object> applicationVO = new HashMap<>();
            applicationVO.put("id", application.getId());
            applicationVO.put("userId", application.getUserId());
            applicationVO.put("cardId", application.getCardId());
            applicationVO.put("cardNo", application.getCardNo());  // 卡号
            applicationVO.put("amount", application.getAmount());  // 退款金额
            applicationVO.put("refundAmount", application.getAmount());  // 兼容前端
            applicationVO.put("balanceBefore", application.getBalanceBefore());  // 退款前余额
            applicationVO.put("reason", application.getReason());
            applicationVO.put("status", application.getStatus());
            applicationVO.put("createdAt", application.getCreatedAt());
            applicationVO.put("processedAt", application.getProcessedAt());  // 处理时间
            applicationVO.put("processBy", application.getProcessBy());  // 处理人ID
            applicationVO.put("processRemark", application.getProcessRemark());  // 处理备注
            
            // 补充审核人名称
            if (application.getProcessBy() != null) {
                User processUser = userMapper.selectById(application.getProcessBy());
                if (processUser != null) {
                    applicationVO.put("processByName", processUser.getNickname());
                } else {
                    applicationVO.put("processByName", "管理员");
                }
            }
            
            // 补充用户信息
            if (application.getUserId() != null) {
                User user = userMapper.selectById(application.getUserId());
                if (user != null) {
                    applicationVO.put("userName", user.getNickname());
                }
            }
            
            // 补充会员卡信息
            if (application.getCardId() != null) {
                MemberCard card = cardMapper.selectById(application.getCardId());
                if (card != null) {
                    applicationVO.put("cardNumber", card.getCardNo());
                    applicationVO.put("currentBalance", card.getBalance());
                }
            }
            
            result.put("code", 200);
            result.put("data", applicationVO);
            result.put("message", "查询成功");
        } catch (Exception e) {
            log.error("获取退款申请详情失败", e);
            result.put("code", 500);
            result.put("message", "获取退款申请详情失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 获取交易记录统计数据
     */
    @GetMapping("/admin/transactions/statistics")
    public Map<String, Object> getTransactionStatistics(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer transactionType,
            @RequestParam(required = false) String paymentMethod,
            @RequestParam(required = false) String remarkKeyword) {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // 查询条件（统计所有交易）
            LambdaQueryWrapper<MemberCardTransaction> wrapper = new LambdaQueryWrapper<>();
            if (userId != null) {
                wrapper.eq(MemberCardTransaction::getUserId, userId);
            }
            if (transactionType != null) {
                wrapper.eq(MemberCardTransaction::getTransactionType, transactionType);
            }
            if (paymentMethod != null && !paymentMethod.isEmpty()) {
                wrapper.eq(MemberCardTransaction::getPaymentMethod, paymentMethod);
            }
            // 备注关键词筛选（用于区分收银台交易）
            if (remarkKeyword != null && !remarkKeyword.isEmpty()) {
                wrapper.like(MemberCardTransaction::getRemark, remarkKeyword);
            }
            
            // 总交易数
            long totalCount = transactionMapper.selectCount(wrapper);
            stats.put("total", totalCount);
            
            // 交易总额（统计绝对值，方便显示）
            List<MemberCardTransaction> transactions = transactionMapper.selectList(wrapper);
            BigDecimal totalAmount = transactions.stream()
                .map(t -> t.getAmount().abs())  // 取绝对值
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.put("totalAmount", totalAmount);
            
            // 今日交易数和今日交易总额
            LocalDate today = LocalDate.now();
            LambdaQueryWrapper<MemberCardTransaction> todayWrapper = new LambdaQueryWrapper<>();
            if (userId != null) {
                todayWrapper.eq(MemberCardTransaction::getUserId, userId);
            }
            if (transactionType != null) {
                todayWrapper.eq(MemberCardTransaction::getTransactionType, transactionType);
            }
            if (paymentMethod != null && !paymentMethod.isEmpty()) {
                todayWrapper.eq(MemberCardTransaction::getPaymentMethod, paymentMethod);
            }
            // 备注关键词筛选（用于区分收银台交易）
            if (remarkKeyword != null && !remarkKeyword.isEmpty()) {
                todayWrapper.like(MemberCardTransaction::getRemark, remarkKeyword);
            }
            todayWrapper.ge(MemberCardTransaction::getCreatedAt, today.atStartOfDay());
            todayWrapper.lt(MemberCardTransaction::getCreatedAt, today.plusDays(1).atStartOfDay());
            
            long todayCount = transactionMapper.selectCount(todayWrapper);
            stats.put("todayCount", todayCount);
            
            // 今日交易总额（统计绝对值）
            List<MemberCardTransaction> todayTransactions = transactionMapper.selectList(todayWrapper);
            BigDecimal todayAmount = todayTransactions.stream()
                .map(t -> t.getAmount().abs())  // 取绝对值
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.put("todayAmount", todayAmount);
            
            // 交易用户数
            long userCount = transactions.stream()
                .map(MemberCardTransaction::getUserId)
                .distinct()
                .count();
            stats.put("userCount", userCount);
            
            // 各类型交易数量
            long rechargeCount = transactionMapper.selectCount(
                new LambdaQueryWrapper<MemberCardTransaction>()
                    .eq(MemberCardTransaction::getTransactionType, 1)
            );
            long consumeCount = transactionMapper.selectCount(
                new LambdaQueryWrapper<MemberCardTransaction>()
                    .eq(MemberCardTransaction::getTransactionType, 2)
            );
            long refundCount = transactionMapper.selectCount(
                new LambdaQueryWrapper<MemberCardTransaction>()
                    .eq(MemberCardTransaction::getTransactionType, 3)
            );
            
            stats.put("rechargeCount", rechargeCount);
            stats.put("consumeCount", consumeCount);
            stats.put("refundCount", refundCount);
            
            result.put("code", 200);
            result.put("data", stats);
        } catch (Exception e) {
            log.error("获取交易统计失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 删除交易记录（仅消费和退款）
     */
    @DeleteMapping("/admin/transactions/{id}")
    public Map<String, Object> deleteTransaction(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            MemberCardTransaction transaction = transactionMapper.selectById(id);
            
            if (transaction == null) {
                result.put("code", 404);
                result.put("message", "交易记录不存在");
                return result;
            }
            
            // 不允许删除充值记录
            if (transaction.getTransactionType() == 1) {
                result.put("code", 400);
                result.put("message", "不允许删除充值记录");
                return result;
            }
            
            transactionMapper.deleteById(id);
            
            result.put("code", 200);
            result.put("message", "删除成功");
        } catch (Exception e) {
            log.error("删除交易记录失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取充值记录统计数据
     */
    @GetMapping("/admin/recharge-records/statistics")
    public Map<String, Object> getRechargeStatistics(
            @RequestParam(required = false) Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> stats = new HashMap<>();
            
            LambdaQueryWrapper<MemberCardTransaction> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MemberCardTransaction::getTransactionType, 1); // 只查充值
            
            if (userId != null) {
                wrapper.eq(MemberCardTransaction::getUserId, userId);
            }
            
            // 总充值次数
            long totalCount = transactionMapper.selectCount(wrapper);
            stats.put("totalCount", totalCount);
            
            // 总充值金额
            List<MemberCardTransaction> recharges = transactionMapper.selectList(wrapper);
            BigDecimal totalAmount = recharges.stream()
                .map(MemberCardTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.put("totalAmount", totalAmount);
            
            // 今日充值金额
            LocalDate today = LocalDate.now();
            LambdaQueryWrapper<MemberCardTransaction> todayWrapper = new LambdaQueryWrapper<>();
            todayWrapper.eq(MemberCardTransaction::getTransactionType, 1);
            if (userId != null) {
                todayWrapper.eq(MemberCardTransaction::getUserId, userId);
            }
            todayWrapper.ge(MemberCardTransaction::getCreatedAt, today.atStartOfDay());
            List<MemberCardTransaction> todayRecharges = transactionMapper.selectList(todayWrapper);
            BigDecimal todayAmount = todayRecharges.stream()
                .map(MemberCardTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.put("todayAmount", todayAmount);
            
            // 充值用户数
            long userCount = recharges.stream()
                .map(MemberCardTransaction::getUserId)
                .distinct()
                .count();
            stats.put("userCount", userCount);
            
            result.put("code", 200);
            result.put("data", stats);
        } catch (Exception e) {
            log.error("获取充值统计失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 删除充值记录（仅失败的记录）
     */
    @DeleteMapping("/admin/recharge-records/{id}")
    public Map<String, Object> deleteRechargeRecord(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            MemberCardTransaction record = transactionMapper.selectById(id);
            
            if (record == null || record.getTransactionType() != 1) {
                result.put("code", 404);
                result.put("message", "充值记录不存在");
                return result;
            }
            
            transactionMapper.deleteById(id);
            
            result.put("code", 200);
            result.put("message", "删除成功");
        } catch (Exception e) {
            log.error("删除充值记录失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 更新交易记录备注
     */
    @PutMapping("/admin/transactions/{id}/remark")
    public Map<String, Object> updateTransactionRemark(@PathVariable Long id,
                                                       @RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            MemberCardTransaction transaction = transactionMapper.selectById(id);
            if (transaction == null) {
                result.put("code", 404);
                result.put("message", "交易记录不存在");
                return result;
            }
            
            String remark = (String) request.get("remark");
            transaction.setRemark(remark);
            transactionMapper.updateById(transaction);
            
            result.put("code", 200);
            result.put("message", "备注更新成功");
        } catch (Exception e) {
            log.error("更新交易备注失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 更新充值记录备注
     */
    @PutMapping("/admin/recharge-records/{id}/remark")
    public Map<String, Object> updateRechargeRecordRemark(@PathVariable Long id,
                                                          @RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            MemberCardTransaction record = transactionMapper.selectById(id);
            if (record == null || record.getTransactionType() != 1) {
                result.put("code", 404);
                result.put("message", "充值记录不存在");
                return result;
            }
            
            String remark = (String) request.get("remark");
            record.setRemark(remark);
            transactionMapper.updateById(record);
            
            result.put("code", 200);
            result.put("message", "备注更新成功");
        } catch (Exception e) {
            log.error("更新充值备注失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 管理员创建退款申请
     */
    @PostMapping("/refund-application")
    public Map<String, Object> createRefundApplication(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long userId = Long.parseLong(request.get("userId").toString());
            String cardNumber = (String) request.get("cardNumber");
            BigDecimal refundAmount = new BigDecimal(request.get("refundAmount").toString());
            String reason = (String) request.get("reason");
            
            // 验证用户是否存在
            User user = userMapper.selectById(userId);
            if (user == null) {
                result.put("code", 404);
                result.put("message", "用户不存在");
                return result;
            }
            
            // 验证会员卡
            LambdaQueryWrapper<MemberCard> cardWrapper = new LambdaQueryWrapper<>();
            cardWrapper.eq(MemberCard::getCardNo, cardNumber);
            MemberCard card = memberCardMapper.selectOne(cardWrapper);
            if (card == null) {
                result.put("code", 404);
                result.put("message", "会员卡不存在");
                return result;
            }
            
            // 验证余额
            if (card.getBalance().compareTo(refundAmount) < 0) {
                result.put("code", 400);
                result.put("message", "退款金额超过会员卡余额");
                return result;
            }
            
            // 创建退款申请
            refundApplicationService.createRefundApplication(userId, refundAmount, reason);
            
            result.put("code", 200);
            result.put("message", "退款申请创建成功");
            log.info("管理员创建退款申请：userId={}, amount={}", userId, refundAmount);
        } catch (Exception e) {
            log.error("创建退款申请失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 导出交易记录
     */
    @GetMapping("/admin/transactions/export")
    public void exportTransactions(HttpServletResponse response,
                                  @RequestParam(required = false) Long userId,
                                  @RequestParam(required = false) Integer transactionType) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("交易记录_" + System.currentTimeMillis(), "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        
        try {
            LambdaQueryWrapper<MemberCardTransaction> wrapper = new LambdaQueryWrapper<>();
            if (userId != null) {
                wrapper.eq(MemberCardTransaction::getUserId, userId);
            }
            if (transactionType != null) {
                wrapper.eq(MemberCardTransaction::getTransactionType, transactionType);
            }
            wrapper.orderByDesc(MemberCardTransaction::getCreatedAt);
            
            List<MemberCardTransaction> list = transactionMapper.selectList(wrapper);
            
            List<TransactionExportDTO> exportList = list.stream().map(transaction -> {
                TransactionExportDTO dto = new TransactionExportDTO();
                dto.setId(transaction.getId());
                dto.setUserId(transaction.getUserId());
                dto.setCardNumber(transaction.getCardId() != null ? transaction.getCardId().toString() : "");
                dto.setTransactionTypeName(getTransactionTypeName(transaction.getTransactionType()));
                dto.setAmount(transaction.getAmount());
                dto.setBalanceBefore(transaction.getBalanceBefore());
                dto.setBalanceAfter(transaction.getBalanceAfter());
                dto.setTransactionNo(transaction.getTransactionNo());
                dto.setPaymentMethod(transaction.getPaymentMethod());
                dto.setDescription(transaction.getRemark() != null ? transaction.getRemark() : "");
                dto.setCreatedAt(transaction.getCreatedAt() != null ? 
                    transaction.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
                return dto;
            }).collect(Collectors.toList());
            
            EasyExcel.write(response.getOutputStream(), TransactionExportDTO.class)
                .sheet("交易记录")
                .doWrite(exportList);
                
        } catch (Exception e) {
            log.error("导出交易记录失败", e);
            response.reset();
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            response.getWriter().println("{\"code\":500,\"message\":\"导出失败:" + e.getMessage() + "\"}");
        }
    }
    
    /**
     * 导出充值记录
     */
    @GetMapping("/admin/recharge-records/export")
    public void exportRechargeRecords(HttpServletResponse response,
                                     @RequestParam(required = false) Long userId) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("充值记录_" + System.currentTimeMillis(), "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        
        try {
            LambdaQueryWrapper<MemberCardTransaction> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MemberCardTransaction::getTransactionType, 1);
            if (userId != null) {
                wrapper.eq(MemberCardTransaction::getUserId, userId);
            }
            wrapper.orderByDesc(MemberCardTransaction::getCreatedAt);
            
            List<MemberCardTransaction> list = transactionMapper.selectList(wrapper);
            
            List<TransactionExportDTO> exportList = list.stream().map(transaction -> {
                TransactionExportDTO dto = new TransactionExportDTO();
                dto.setId(transaction.getId());
                dto.setUserId(transaction.getUserId());
                dto.setCardNumber(transaction.getCardId() != null ? transaction.getCardId().toString() : "");
                dto.setTransactionTypeName("充值");
                dto.setAmount(transaction.getAmount());
                dto.setBalanceBefore(transaction.getBalanceBefore());
                dto.setBalanceAfter(transaction.getBalanceAfter());
                dto.setTransactionNo(transaction.getTransactionNo());
                dto.setPaymentMethod(transaction.getPaymentMethod());
                dto.setDescription(transaction.getRemark() != null ? transaction.getRemark() : "");
                dto.setCreatedAt(transaction.getCreatedAt() != null ? 
                    transaction.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
                return dto;
            }).collect(Collectors.toList());
            
            EasyExcel.write(response.getOutputStream(), TransactionExportDTO.class)
                .sheet("充值记录")
                .doWrite(exportList);
                
        } catch (Exception e) {
            log.error("导出充值记录失败", e);
            response.reset();
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            response.getWriter().println("{\"code\":500,\"message\":\"导出失败:" + e.getMessage() + "\"}");
        }
    }
    
    /**
     * 导出退款申请记录
     */
    @GetMapping("/refund-applications/export")
    public void exportRefundApplications(HttpServletResponse response,
                                        @RequestParam(required = false) Integer status) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("退款申请_" + System.currentTimeMillis(), "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        
        try {
            LambdaQueryWrapper<RefundApplicationVO> wrapper = new LambdaQueryWrapper<>();
            if (status != null) {
                wrapper.eq(RefundApplicationVO::getStatus, status);
            }
            wrapper.orderByDesc(RefundApplicationVO::getCreatedAt);
            
            Page<RefundApplicationVO> pageData = refundApplicationService.getRefundApplicationPage(1, 10000, status, null);
            
            EasyExcel.write(response.getOutputStream(), RefundApplicationVO.class)
                .sheet("退款申请")
                .doWrite(pageData.getRecords());
                
        } catch (Exception e) {
            log.error("导出退款申请失败", e);
            response.reset();
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            response.getWriter().println("{\"code\":500,\"message\":\"导出失败:" + e.getMessage() + "\"}");
        }
    }
    
    /**
     * 获取交易类型名称
     */
    private String getTransactionTypeName(Integer type) {
        if (type == null) return "未知";
        switch (type) {
            case 1: return "充值";
            case 2: return "消费";
            case 3: return "退款";
            default: return "其他";
        }
    }
    
    /**
     * 批量删除交易记录（仅消费和退款）
     */
    @DeleteMapping("/admin/transactions/batch")
    public Map<String, Object> batchDeleteTransactions(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            @SuppressWarnings("unchecked")
            List<Long> ids = (List<Long>) request.get("ids");
            
            if (ids == null || ids.isEmpty()) {
                result.put("code", 400);
                result.put("message", "请选择要删除的记录");
                return result;
            }
            
            // 检查是否包含充值记录
            LambdaQueryWrapper<MemberCardTransaction> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(MemberCardTransaction::getId, ids);
            List<MemberCardTransaction> transactions = transactionMapper.selectList(wrapper);
            
            long rechargeCount = transactions.stream()
                .filter(t -> t.getTransactionType() == 1)
                .count();
                
            if (rechargeCount > 0) {
                result.put("code", 400);
                result.put("message", "选中的记录中包含" + rechargeCount + "条充值记录，充值记录不允许删除");
                return result;
            }
            
            // 执行批量删除
            int deleteCount = transactionMapper.deleteBatchIds(ids);
            
            result.put("code", 200);
            result.put("message", "成功删除" + deleteCount + "条记录");
            result.put("data", deleteCount);
        } catch (Exception e) {
            log.error("批量删除交易记录失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 批量删除充值记录
     */
    @DeleteMapping("/admin/recharge-records/batch")
    public Map<String, Object> batchDeleteRechargeRecords(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            @SuppressWarnings("unchecked")
            List<Long> ids = (List<Long>) request.get("ids");
            
            if (ids == null || ids.isEmpty()) {
                result.put("code", 400);
                result.put("message", "请选择要删除的记录");
                return result;
            }
            
            // 限制批量操作数量
            if (ids.size() > 1000) {
                result.put("code", 400);
                result.put("message", "一次最多删除1000条记录");
                return result;
            }
            
            // 验证都是充值记录
            LambdaQueryWrapper<MemberCardTransaction> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(MemberCardTransaction::getId, ids);
            wrapper.eq(MemberCardTransaction::getTransactionType, 1);
            long count = transactionMapper.selectCount(wrapper);
            
            if (count != ids.size()) {
                result.put("code", 400);
                result.put("message", "选中的记录中包含非充值记录");
                return result;
            }
            
            // 执行批量删除
            int deleteCount = transactionMapper.deleteBatchIds(ids);
            
            result.put("code", 200);
            result.put("message", "成功删除" + deleteCount + "条记录");
            result.put("data", deleteCount);
        } catch (Exception e) {
            log.error("批量删除充值记录失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 单个审核退款申请 - 通过
     */
    @PostMapping("/refund-applications/{id}/approve")
    public Map<String, Object> approveRefundApplication(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String processRemark = request != null ? (String) request.get("processRemark") : "审核通过";
            refundApplicationService.auditRefundApplication(id, 1, processRemark, 1L); // 1-通过
            result.put("code", 200);
            result.put("message", "审核通过成功");
        } catch (Exception e) {
            log.error("审核退款申请失败: id=" + id, e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 单个审核退款申请 - 拒绝
     */
    @PostMapping("/refund-applications/{id}/reject")
    public Map<String, Object> rejectRefundApplication(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String processRemark = request != null ? (String) request.get("processRemark") : "审核拒绝";
            refundApplicationService.auditRefundApplication(id, 2, processRemark, 1L); // 2-拒绝
            result.put("code", 200);
            result.put("message", "审核拒绝成功");
        } catch (Exception e) {
            log.error("审核退款申请失败: id=" + id, e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 批量审核退款申请
     */
    @PutMapping("/refund-applications/batch-audit")
    public Map<String, Object> batchAuditRefundApplications(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            @SuppressWarnings("unchecked")
            List<Long> ids = (List<Long>) request.get("ids");
            Integer status = (Integer) request.get("status"); // 1-通过，2-拒绝
            String processRemark = (String) request.get("processRemark");
            
            if (ids == null || ids.isEmpty()) {
                result.put("code", 400);
                result.put("message", "请选择要审核的申请");
                return result;
            }
            
            if (status == null || (status != 1 && status != 2)) {
                result.put("code", 400);
                result.put("message", "审核状态不正确");
                return result;
            }
            
            // 限制批量操作数量
            if (ids.size() > 100) {
                result.put("code", 400);
                result.put("message", "一次最多审核100条申请");
                return result;
            }
            
            int successCount = 0;
            int failCount = 0;
            
            for (Long id : ids) {
                try {
                    refundApplicationService.auditRefundApplication(id, status, processRemark, 1L);
                    successCount++;
                } catch (Exception e) {
                    log.error("审核退款申请失败: id=" + id, e);
                    failCount++;
                }
            }
            
            result.put("code", 200);
            result.put("message", "批量审核完成：成功" + successCount + "条，失败" + failCount + "条");
            Map<String, Integer> data = new HashMap<>();
            data.put("success", successCount);
            data.put("fail", failCount);
            result.put("data", data);
        } catch (Exception e) {
            log.error("批量审核退款申请失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 用户申请注销会员卡
     */
    @PostMapping("/cancel")
    public Map<String, Object> cancelMemberCard(@RequestAttribute("userId") Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 查询用户的会员卡
            LambdaQueryWrapper<MemberCard> cardWrapper = new LambdaQueryWrapper<>();
            cardWrapper.eq(MemberCard::getUserId, userId);
            MemberCard card = memberCardMapper.selectOne(cardWrapper);
            
            if (card == null) {
                result.put("code", 404);
                result.put("message", "您还未开通会员卡");
                return result;
            }
            
            if (card.getStatus() == 0) {
                result.put("code", 400);
                result.put("message", "会员卡已注销");
                return result;
            }
            
            // 前置条件检查
            Map<String, Object> checkResult = checkCancelConditions(card);
            if ((Integer) checkResult.get("code") != 200) {
                return checkResult;
            }
            
            // 将会员卡状态改为已注销
            card.setStatus(0);
            memberCardMapper.updateById(card);
            
            result.put("code", 200);
            result.put("message", "注销成功");
            result.put("data", checkResult.get("data"));
            log.info("用户注销会员卡成功: userId={}, cardId={}", userId, card.getId());
        } catch (Exception e) {
            log.error("注销会员卡失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 检查注销前置条件
     */
    private Map<String, Object> checkCancelConditions(MemberCard card) {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> warnings = new HashMap<>();
        
        // 硬性条件1：余额必须为0
        if (card.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            result.put("code", 400);
            result.put("message", "会员卡余额不为0，请先提现或消费完余额");
            return result;
        }
        
        // 硬性条件2：没有进行中的订单
        // TODO: 检查订单状态
        
        // 硬性条件3：没有待处理的退款申请
        LambdaQueryWrapper<MemberCardRefundApplication> refundWrapper = new LambdaQueryWrapper<>();
        refundWrapper.eq(MemberCardRefundApplication::getCardId, card.getId());
        refundWrapper.eq(MemberCardRefundApplication::getStatus, 0); // 待审核
        long pendingRefundCount = refundApplicationMapper.selectCount(refundWrapper);
        
        if (pendingRefundCount > 0) {
            result.put("code", 400);
            result.put("message", "您有待处理的退款申请，请等待处理完成");
            return result;
        }
        
        // 软性提醒：未使用的优惠券
        LambdaQueryWrapper<UserCoupon> couponWrapper = new LambdaQueryWrapper<>();
        couponWrapper.eq(UserCoupon::getUserId, card.getUserId());
        couponWrapper.eq(UserCoupon::getStatus, 0); // 未使用
        long unusedCouponCount = userCouponMapper.selectCount(couponWrapper);
        
        if (unusedCouponCount > 0) {
            warnings.put("unusedCoupons", unusedCouponCount);
        }
        
        result.put("code", 200);
        result.put("data", warnings);
        return result;
    }
    
    /**
     * 根据交易类型和支付方式生成默认交易说明
     */
    private String getDefaultRemark(Integer transactionType, String paymentMethod) {
        if (transactionType == null) {
            return "会员卡交易";
        }
        
        switch (transactionType) {
            case 1: // 充值
                if ("WECHAT".equals(paymentMethod)) {
                    return "微信充值";
                } else if ("ALIPAY".equals(paymentMethod)) {
                    return "支付宝充值";
                } else {
                    return "会员卡充值";
                }
            case 2: // 消费
                return "会员卡消费";
            case 3: // 退款
                return "订单退款";
            case 4: // 冻结
                return "余额冻结";
            case 5: // 解冻
                return "余额解冻";
            case 6: // 过期
                return "余额过期";
            default:
                return "会员卡交易";
        }
    }
    
    /**
     * 【管理端】重新计算所有会员卡的累计充值和累计消费
     * 用于修复历史数据问题
     */
    @PostMapping("/admin/recalculate-statistics")
    public Map<String, Object> recalculateStatistics() {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> stats = memberCardService.recalculateAllStatistics();
            result.put("code", 200);
            result.put("message", "重新计算完成");
            result.put("data", stats);
        } catch (Exception e) {
            log.error("重新计算累计统计失败", e);
            result.put("code", 500);
            result.put("message", "重新计算失败: " + e.getMessage());
        }
        return result;
    }
}
