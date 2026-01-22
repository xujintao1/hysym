package com.mallmember.config;

import com.mallmember.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Web MVC配置
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Value("${upload.path:/app/uploads}")
    private String uploadPath;

    @Value("${upload.url-prefix:/uploads}")
    private String urlPrefix;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**") // 拦截所有API请求
                .excludePathPatterns(
                        // === 认证登录接口（不需要Token） ===
                        // 钉钉小程序登录接口
                        "/api/dingtalk/login",              // 钉钉免登登录
                        "/api/dingtalk/check-login",        // 检查登录状态
                        "/api/dingtalk/jsapi-signature",    // JS-API签名
                        // 主要登录接口
                        "/api/auth/wechat/login",           // 微信登录（主要使用）
                        "/api/auth/phone/login",            // 手机号登录
                        "/api/auth/phone/quick-login",      // 手机快捷登录（微信获取手机号）
                        "/api/auth/sms/send",               // 发送短信验证码
                        "/api/auth/token/refresh",          // Token刷新
                        
                        // 备用登录接口
                        "/api/wx/login",                    // 微信登录（备用）
                        "/api/wx/refresh-token",            // Token刷新（备用）
                        
                        // 小程序登录接口
                        "/api/miniprogram/auth/wechat-login", // 小程序微信登录
                        "/api/miniprogram/auth/login",        // 兼容旧版本路径
                        // 管理后台登录
                        "/api/admin/login",
                        "/api/sys-admin/login",
                        
                        // === 微信支付回调（不需要Token） ===
                        "/api/payment/notify",              // 支付回调
                        "/api/payment/wx/notify",           // 微信支付回调（新）
                        "/api/payment/wx/refund/notify",    // 微信退款回调
                        "/api/refund/notify",               // 退款回调（旧）
                        // 钉钉小程序管理端接口（开发阶段暂时开放）
                        "/api/dashboard/**",            // 仪表盘接口（/api/dashboard/full等）
                        "/api/finance/**",              // 财务管理接口
                        "/api/order/list",              // 订单列表
                        "/api/order/statistics",        // 订单统计
                        "/api/order/*/detail",          // 订单详情
                        "/api/order/*/deliver",         // 订单发货
                        // 注意：/api/order/merchant/** 需要JWT验证获取用户ID，不能排除
                        "/api/user/list",               // 会员列表
                        "/api/user/statistics",         // 用户统计
                        // 注意：/api/user/info 需要JWT验证，不能排除
                        // "/api/user/*",               // 会员详情（已移除，改为精确匹配）
                        // 注意：/api/member-card/** 需要JWT验证获取用户ID，已从排除列表移除
                        "/api/member-card/admin/**",    // 会员卡管理后台接口（公开）
                        "/api/member-card/list",        // 会员卡列表（管理后台）
                        "/api/member-card/refund-applications", // 退款申请列表（管理后台）
                        "/api/member-card/qrcode",      // 二维码生成接口（公开，通过URL参数传递token）
                        // 首页公开接口
                        "/api/banner/active",
                        "/api/banner/list",
                        "/api/banner/*",
                        "/api/theme-tags/**",
                        "/api/newbie-package/active",
                        "/api/newbie-package/list",
                        "/api/newbie-package/*",
                        "/api/group-buying/list",
                        "/api/group-buying/*",
                        "/api/good-price/active",
                        "/api/good-price/list",
                        "/api/good-price/*",
                        "/api/shops/**",         // 店铺所有接口（公开访问）
                        "/api/shop-categories/**", // 店铺分类接口（公开访问）
                        "/api/upload/**",        // 上传接口（后台管理使用）
                        "/api/product-recommendations/**",
                        "/api/product/list",
                        "/api/product/*",
                        "/api/product/*/detail",
                        "/api/brand/list",
                        "/api/brand/*",
                        "/api/category/**",
                        "/api/category-day/**",
                        "/api/coupon/center/**",  // 领券中心公开接口
                        "/api/coupon/shop/**",    // 店铺优惠券公开接口
                        // 公告（小程序端公开访问，无需登录）
                        "/api/announcement/**",  // 公告列表和详情都公开
                        // 招聘信息（小程序端公开访问，无需登录）
                        "/api/recruitment",     // 招聘列表
                        "/api/recruitment/*",   // 招聘详情
                        // 招商合作（小程序端公开访问，无需登录）
                        "/api/rental/**",       // 招商合作列表和详情
                        // 活动（小程序端公开访问，报名操作除外）
                        "/api/activity/list",   // 活动列表
                        "/api/activity/*",      // 活动详情（但不包括signup等操作）
                        "/api/activity/*/qrcode", // 活动二维码
                        // 积分商城（小程序端公开访问，兑换操作除外）
                        "/api/points-mall/products",      // 商品列表
                        "/api/points-mall/products/*",    // 商品详情
                        // 系统配置（小程序端公开访问）
                        "/api/config/customer-service",
                        "/api/config/points-rule",
                        "/api/config/faq",
                        // 积分规则（支付即积分页面公开访问）
                        "/api/points/rules",
                        "/api/points/rules/**",
                        // 系统图标配置（小程序端公开访问）
                        "/api/system/icons/**",
                        // 停车场管理（后台管理系统需要访问）
                        "/api/parking/**",
                        // Swagger文档
                        "/swagger-ui/**",
                        "/swagger-resources/**",
                        "/v3/api-docs/**",
                        "/webjars/**",
                        // 静态资源
                        "/uploads/**"
                );
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * 配置静态资源处理器，映射上传文件访问路径
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射上传文件的访问路径
        registry.addResourceHandler(urlPrefix + "/**")
                .addResourceLocations("file:" + uploadPath + "/");
    }

    /**
     * 配置消息转换器，确保响应使用UTF-8编码
     */
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        // 配置String类型的消息转换器，使用UTF-8编码
        StringHttpMessageConverter stringConverter = new StringHttpMessageConverter(StandardCharsets.UTF_8);
        stringConverter.setWriteAcceptCharset(false); // 禁止在响应头中添加Accept-Charset
        converters.add(0, stringConverter); // 添加到第一个位置，优先使用
    }
}
