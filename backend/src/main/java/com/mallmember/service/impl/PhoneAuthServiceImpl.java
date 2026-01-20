package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mallmember.dto.PhoneLoginDTO;
import com.mallmember.entity.User;
import com.mallmember.mapper.UserMapper;
import com.mallmember.service.IPhoneAuthService;
import com.mallmember.service.ISmsService;
import com.mallmember.util.JwtUtil;
import com.mallmember.vo.LoginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;

/**
 * 手机号认证服务实现
 */
@Slf4j
@Service
public class PhoneAuthServiceImpl implements IPhoneAuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ISmsService smsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    @Transactional
    public LoginVO login(PhoneLoginDTO loginDTO) {
        try {
            // 1. 验证验证码
            if (!smsService.verifyCode(loginDTO.getPhone(), loginDTO.getCode())) {
                throw new RuntimeException("验证码错误或已过期");
            }

            // 2. 查询用户是否存在
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getPhone, loginDTO.getPhone());
            User user = userMapper.selectOne(wrapper);

            boolean isNewUser = false;

            // 3. 如果用户不存在，创建新用户
            if (user == null) {
                isNewUser = true;
                user = new User();
                user.setPhone(loginDTO.getPhone());
                user.setNickName("手机用户" + loginDTO.getPhone().substring(7));
                user.setMemberLevel(1); // 默认普通会员
                user.setPoints(0);
                user.setBalance(BigDecimal.ZERO);
                user.setStatus(1); // 正常状态
                user.setGender(0); // 未知
                user.setCreateTime(DateTimeUtil.now());
                user.setUpdateTime(DateTimeUtil.now());

                // 如果提供了openid，绑定微信
                if (loginDTO.getOpenid() != null && !loginDTO.getOpenid().isEmpty()) {
                    user.setOpenid(loginDTO.getOpenid());
                }

                userMapper.insert(user);
                log.info("创建新用户: userId={}, phone={}", user.getId(), loginDTO.getPhone());
            } else {
                // 4. 更新登录时间
                user.setLastLoginTime(DateTimeUtil.now());
                user.setUpdateTime(DateTimeUtil.now());

                // 如果提供了openid并且用户还没有绑定，进行绑定
                if (loginDTO.getOpenid() != null && !loginDTO.getOpenid().isEmpty() 
                    && (user.getOpenid() == null || user.getOpenid().isEmpty())) {
                    user.setOpenid(loginDTO.getOpenid());
                    log.info("绑定微信: userId={}, openid={}", user.getId(), loginDTO.getOpenid());
                }

                userMapper.updateById(user);
                log.info("更新用户信息: userId={}", user.getId());
            }

            // 5. 生成JWT Token（使用phone作为标识）
            Long shopId = user.getShopId();
            String role = (shopId != null) ? "MERCHANT" : "USER";
            String openidOrPhone = user.getOpenid() != null ? user.getOpenid() : user.getPhone();
            String token = jwtUtil.generateToken(user.getId(), openidOrPhone, shopId, role);

            // 6. 构建返回结果
            return LoginVO.builder()
                    .token(token)
                    .userId(user.getId())
                    .nickName(user.getNickname())
                    .avatarUrl(user.getAvatarUrl())
                    .memberLevel(user.getMemberLevel())
                    .isNewUser(isNewUser)
                    .shopId(shopId)
                    .role(role)
                    .build();

        } catch (Exception e) {
            log.error("手机号登录失败: phone={}", loginDTO.getPhone(), e);
            throw new RuntimeException("登录失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean bindPhone(Long userId, String phone, String code) {
        try {
            // 1. 验证验证码
            if (!smsService.verifyCode(phone, code)) {
                throw new RuntimeException("验证码错误或已过期");
            }

            // 2. 检查手机号是否已被其他用户绑定
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getPhone, phone);
            User existUser = userMapper.selectOne(wrapper);

            if (existUser != null && !existUser.getId().equals(userId)) {
                throw new RuntimeException("该手机号已被其他用户绑定");
            }

            // 3. 更新用户手机号
            User user = userMapper.selectById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }

            user.setPhone(phone);
            user.setUpdateTime(DateTimeUtil.now());
            userMapper.updateById(user);

            log.info("绑定手机号成功: userId={}, phone={}", userId, phone);
            return true;

        } catch (Exception e) {
            log.error("绑定手机号失败: userId={}, phone={}", userId, phone, e);
            throw new RuntimeException("绑定失败: " + e.getMessage());
        }
    }
}
