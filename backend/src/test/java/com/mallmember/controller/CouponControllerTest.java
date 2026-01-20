package com.mallmember.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mallmember.entity.Coupon;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 优惠券管理API集成测试
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CouponControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetCouponList() throws Exception {
        mockMvc.perform(get("/api/coupon/list")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").exists());
    }

    @Test
    void testGetCouponListWithFilters() throws Exception {
        mockMvc.perform(get("/api/coupon/list")
                        .param("current", "1")
                        .param("size", "10")
                        .param("name", "测试")
                        .param("type", "DISCOUNT")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testCreateCoupon() throws Exception {
        Coupon coupon = new Coupon();
        coupon.setName("测试优惠券");
        coupon.setType("DISCOUNT");
        coupon.setDiscount(new BigDecimal("0.8"));
        coupon.setMinAmount(new BigDecimal("100"));
        coupon.setTotalCount(1000);
        coupon.setUsedCount(0);
        coupon.setReceiveCount(0);
        coupon.setStartTime(LocalDateTime.now());
        coupon.setEndTime(LocalDateTime.now().plusDays(30));
        coupon.setStatus(1);

        String couponJson = objectMapper.writeValueAsString(coupon);

        mockMvc.perform(post("/api/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(couponJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUpdateCoupon() throws Exception {
        Coupon coupon = new Coupon();
        coupon.setId(1L);
        coupon.setName("更新后的优惠券");
        coupon.setStatus(1);

        String couponJson = objectMapper.writeValueAsString(coupon);

        mockMvc.perform(put("/api/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(couponJson))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateCouponStatus() throws Exception {
        mockMvc.perform(put("/api/coupon/1/status")
                        .param("status", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testDeleteCoupon() throws Exception {
        mockMvc.perform(delete("/api/coupon/999"))
                .andExpect(status().isOk());
    }
}
