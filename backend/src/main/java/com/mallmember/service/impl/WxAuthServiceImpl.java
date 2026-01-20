package com.mallmember.service.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mallmember.dto.WxLoginDTO;
import com.mallmember.entity.MemberUser;
import com.mallmember.mapper.MemberUserMapper;
import com.mallmember.service.IWxAuthService;
import com.mallmember.service.PointsService;
import com.mallmember.util.JwtUtil;
import com.mallmember.vo.LoginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.mallmember.util.DateTimeUtil;

/**
 * 微信认证服务实现
 */
@Slf4j
@Service
public class WxAuthServiceImpl implements IWxAuthService {

    @Autowired
    private WxMaService wxMaService;

    @Autowired
    private MemberUserMapper memberUserMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PointsService pointsService;

    @Override
    @Transactional
    public LoginVO login(WxLoginDTO loginDTO) {
        try {
            String openid;
            
            // 开发测试模式：根据不同的测试code映射到不同的测试账号
            // 支持测试多个身份：普通用户、商户等
            if (loginDTO.getCode() != null && loginDTO.getCode().startsWith("dev_test_")) {
                log.info("🔧 开发测试模式登录");
                // 使用code作为openid的一部分，这样不同的测试code会创建不同的账号
                openid = "test_openid_" + loginDTO.getCode().substring(9);
                log.info("测试openid: {}", openid);
            } else {
                // 正式模式：调用微信接口获取openid和session_key
                log.info("开始微信登录，code={}", loginDTO.getCode());
                WxMaJscode2SessionResult session = wxMaService.getUserService()
                        .getSessionInfo(loginDTO.getCode());
                openid = session.getOpenid();
            }
            log.info("获取到openid: {}", openid);

            // 2. 查询用户是否存在
            LambdaQueryWrapper<MemberUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MemberUser::getOpenid, openid);
            MemberUser user = memberUserMapper.selectOne(wrapper);

            boolean isNewUser = false;
            
            // 3. 处理用户登录逻辑 - 2025-12-30 更新清理逻辑
            if (user == null) {
                // 3.1 新用户：创建账号
                isNewUser = true;
                user = new MemberUser();
                user.setOpenid(openid);
                user.setNickname(loginDTO.getNickName() != null ? loginDTO.getNickName() : "微信用户");
                user.setAvatarUrl(loginDTO.getAvatarUrl());
                user.setGender(loginDTO.getGender() != null ? loginDTO.getGender() : 0);
                user.setMemberLevel(1); // 默认普通会员
                user.setPoints(0);
                user.setBalance(BigDecimal.ZERO);
                user.setStatus(1); // 正常状态
                user.setShopId(null); // 默认为普通用户，非商户
                user.setCreateTime(DateTimeUtil.now());
                user.setUpdateTime(DateTimeUtil.now());
                
                memberUserMapper.insert(user);
                log.info("创建新用户: userId={}, openid={}", user.getId(), openid);
                
                // 发放注册积分（从积分规则表动态获取）
                try {
                    List<com.mallmember.entity.PointsRule> rules = pointsService.getPointsRulesByType("REGISTER");
                    if (!rules.isEmpty()) {
                        com.mallmember.entity.PointsRule rule = rules.get(0);
                        if (rule.getStatus() != null && rule.getStatus() == 1) {
                            int points = rule.getPoints() != null ? rule.getPoints() : 10;
                            pointsService.addPoints(user.getId(), points, "REGISTER", "新用户注册赠送积分", null);
                            log.info("新用户注册积分发放成功: userId={}, points={}", user.getId(), points);
                        }
                    } else {
                        log.info("未配置注册积分规则，跳过积分发放: userId={}", user.getId());
                    }
                } catch (Exception e) {
                    log.error("新用户注册积分发放失败: userId={}, error={}", user.getId(), e.getMessage());
                }
            } else if (user.getStatus() != null && user.getStatus() == -1) {
                // 3.2 已注销用户再次登录：重新激活账号（重置数据，作为新用户）
                log.info("检测到已注销用户登录，将重新激活账号: userId={}, openid={}", user.getId(), openid);
                isNewUser = true; // 标记为新用户，给予新用户体验
                
                // 重置用户数据
                user.setNickname(loginDTO.getNickName() != null ? loginDTO.getNickName() : "微信用户");
                user.setAvatarUrl(loginDTO.getAvatarUrl());
                user.setGender(loginDTO.getGender() != null ? loginDTO.getGender() : 0);
                user.setMemberLevel(1); // 重置为普通会员
                user.setPoints(0); // 清零积分
                user.setBalance(BigDecimal.ZERO); // 清零余额
                user.setStatus(1); // 恢复正常状态
                user.setShopId(null); // 清除商户身份
                user.setHasCard(0); // 清除会员卡状态
                user.setUpdateTime(DateTimeUtil.now());
                
                memberUserMapper.updateById(user);
                log.info("已注销用户重新激活成功: userId={}", user.getId());
                
                // 清理旧数据：会员卡、积分记录、会员卡交易记录
                try {
                    int cardCount = memberUserMapper.cancelMemberCardsByUserId(user.getId());
                    log.info("已注销用户的会员卡已清理: userId={}, 影响行数={}", user.getId(), cardCount);
                    
                    int pointsCount = memberUserMapper.deletePointsRecordsByUserId(user.getId());
                    log.info("已注销用户的积分记录已清理: userId={}, 影响行数={}", user.getId(), pointsCount);
                    
                    int transactionCount = memberUserMapper.deleteMemberCardTransactionsByUserId(user.getId());
                    log.info("已注销用户的会员卡交易记录已清理: userId={}, 影响行数={}", user.getId(), transactionCount);
                } catch (Exception e) {
                    log.error("清理旧数据失败: userId={}, error={}", user.getId(), e.getMessage(), e);
                }
                
                // 发放注册积分（重新激活视同新用户）
                try {
                    List<com.mallmember.entity.PointsRule> rules = pointsService.getPointsRulesByType("REGISTER");
                    if (!rules.isEmpty()) {
                        com.mallmember.entity.PointsRule rule = rules.get(0);
                        if (rule.getStatus() != null && rule.getStatus() == 1) {
                            int points = rule.getPoints() != null ? rule.getPoints() : 10;
                            pointsService.addPoints(user.getId(), points, "REGISTER", "账号重新激活赠送积分", null);
                            log.info("账号重新激活积分发放成功: userId={}, points={}", user.getId(), points);
                        }
                    }
                } catch (Exception e) {
                    log.error("账号重新激活积分发放失败: userId={}, error={}", user.getId(), e.getMessage());
                }
            } else {
                // 4. 更新用户信息
                if (loginDTO.getNickName() != null) {
                    user.setNickname(loginDTO.getNickName());
                }
                if (loginDTO.getAvatarUrl() != null) {
                    user.setAvatarUrl(loginDTO.getAvatarUrl());
                }
                if (loginDTO.getGender() != null) {
                    user.setGender(loginDTO.getGender());
                }
                user.setLastLoginTime(DateTimeUtil.now());
                user.setUpdateTime(DateTimeUtil.now());
                
                memberUserMapper.updateById(user);
                log.info("更新用户信息: userId={}, shopId={}", user.getId(), user.getShopId());
            }

            // 5. 判断用户角色
            Long shopId = user.getShopId();
            String role = (shopId != null && shopId > 0) ? "MERCHANT" : "USER";
            log.info("用户角色判定: userId={}, shopId={}, role={}", user.getId(), shopId, role);

            // 6. 生成JWT Token（包含角色信息）
            String token = jwtUtil.generateToken(user.getId(), openid, shopId, role);

            // 7. 构建返回结果
            return LoginVO.builder()
                    .token(token)
                    .userId(user.getId())
                    .nickName(user.getNickname())
                    .avatarUrl(user.getAvatarUrl())
                    .memberLevel(user.getMemberLevel())
                    .shopId(shopId)  // 返回店铺ID
                    .role(role)      // 返回用户角色
                    .openid(openid)  // 返回openid用于支付
                    .isNewUser(isNewUser)
                    .build();

        } catch (Exception e) {
            log.error("微信登录失败", e);
            throw new RuntimeException("登录失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public LoginVO phoneQuickLogin(String code, String encryptedData, String iv) {
        try {
            log.info("手机快捷登录开始 - code: {}", code);
            
            // 1. 通过code获取session信息（包含openid和session_key）
            WxMaJscode2SessionResult session = wxMaService.getUserService().getSessionInfo(code);
            String openid = session.getOpenid();
            String sessionKey = session.getSessionKey();
            log.info("获取到openid: {}, sessionKey: {}...", openid, sessionKey.substring(0, 4));
            
            // 2. 解密手机号
            cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo phoneInfo = 
                wxMaService.getUserService().getPhoneNoInfo(sessionKey, encryptedData, iv);
            String phone = phoneInfo.getPurePhoneNumber();
            log.info("解密获取到手机号: {}****{}", phone.substring(0, 3), phone.substring(phone.length() - 4));
            
            // 3. 查询用户是否存在（以手机号为唯一标识）
            // 设计原则：不同手机号 = 不同用户，与万达/吾悦广场小程序一致
            LambdaQueryWrapper<MemberUser> phoneWrapper = new LambdaQueryWrapper<>();
            phoneWrapper.eq(MemberUser::getPhone, phone);
            MemberUser user = memberUserMapper.selectOne(phoneWrapper);
            
            // 如果通过手机号找到了用户，更新openid（支持换设备登录）
            if (user != null && !openid.equals(user.getOpenid())) {
                user.setOpenid(openid);
                memberUserMapper.updateById(user);
                log.info("用户换设备登录，更新openid - userId: {}, phone: {}", user.getId(), phone);
            }
            
            boolean isNewUser = false;
            
            // 4. 处理用户登录逻辑
            if (user == null) {
                // 新用户：创建账号
                isNewUser = true;
                user = new MemberUser();
                user.setOpenid(openid);
                user.setPhone(phone);
                user.setNickname("商贸城用户");
                user.setMemberLevel(1);
                user.setPoints(0);
                user.setBalance(BigDecimal.ZERO);
                user.setStatus(1);
                user.setHasCard(0);
                user.setCreateTime(LocalDateTime.now());
                user.setUpdateTime(LocalDateTime.now());
                memberUserMapper.insert(user);
                log.info("创建新用户成功 - userId: {}, phone: {}", user.getId(), phone);
                
                // 发放注册积分（从积分规则表动态获取）
                try {
                    List<com.mallmember.entity.PointsRule> rules = pointsService.getPointsRulesByType("REGISTER");
                    if (!rules.isEmpty()) {
                        com.mallmember.entity.PointsRule rule = rules.get(0);
                        if (rule.getStatus() != null && rule.getStatus() == 1) {
                            int points = rule.getPoints() != null ? rule.getPoints() : 10;
                            pointsService.addPoints(user.getId(), points, "REGISTER", "新用户注册赠送积分", null);
                            log.info("新用户注册积分发放成功: userId={}, points={}", user.getId(), points);
                        }
                    } else {
                        log.info("未配置注册积分规则，跳过积分发放: userId={}", user.getId());
                    }
                } catch (Exception e) {
                    log.error("新用户注册积分发放失败: userId={}, error={}", user.getId(), e.getMessage());
                }
            } else {
                // 老用户：更新登录时间
                user.setUpdateTime(LocalDateTime.now());
                memberUserMapper.updateById(user);
                log.info("用户登录成功 - userId: {}, phone: {}", user.getId(), phone);
            }
            
            // 5. 获取店铺ID和角色
            Long shopId = user.getShopId();
            String role = (shopId != null && shopId > 0) ? "MERCHANT" : "USER";
            
            // 6. 生成Token
            String token = jwtUtil.generateToken(user.getId(), openid, shopId, role);
            
            // 7. 构建返回结果
            return LoginVO.builder()
                    .token(token)
                    .userId(user.getId())
                    .nickName(user.getNickname())
                    .avatarUrl(user.getAvatarUrl())
                    .memberLevel(user.getMemberLevel())
                    .shopId(shopId)
                    .role(role)
                    .openid(openid)
                    .isNewUser(isNewUser)
                    .build();
                    
        } catch (Exception e) {
            log.error("手机快捷登录失败", e);
            throw new RuntimeException("登录失败: " + e.getMessage());
        }
    }

    @Override
    public String refreshToken(String oldToken) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(oldToken);
            if (userId == null) {
                throw new RuntimeException("Token无效");
            }

            MemberUser user = memberUserMapper.selectById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }

            // 刷新Token时也包含角色信息
            Long shopId = user.getShopId();
            String role = (shopId != null && shopId > 0) ? "MERCHANT" : "USER";
            return jwtUtil.generateToken(user.getId(), user.getOpenid(), shopId, role);
        } catch (Exception e) {
            log.error("刷新Token失败", e);
            throw new RuntimeException("刷新Token失败: " + e.getMessage());
        }
    }
}
