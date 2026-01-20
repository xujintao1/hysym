package com.mallmember.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mallmember.entity.Promotion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 活动管理API集成测试
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PromotionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetPromotionList() throws Exception {
        mockMvc.perform(get("/api/promotion/list")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").exists());
    }

    @Test
    void testGetPromotionListWithFilters() throws Exception {
        mockMvc.perform(get("/api/promotion/list")
                        .param("current", "1")
                        .param("size", "10")
                        .param("title", "测试")
                        .param("type", "FLASH_SALE")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testCreatePromotion() throws Exception {
        Promotion promotion = new Promotion();
        promotion.setTitle("测试活动");
        promotion.setType("FLASH_SALE");
        promotion.setDescription("测试活动描述");
        promotion.setStartTime(LocalDateTime.now());
        promotion.setEndTime(LocalDateTime.now().plusDays(7));
        promotion.setStatus(1);

        String promotionJson = objectMapper.writeValueAsString(promotion);

        mockMvc.perform(post("/api/promotion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(promotionJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUpdatePromotion() throws Exception {
        Promotion promotion = new Promotion();
        promotion.setId(1L);
        promotion.setTitle("更新后的活动");
        promotion.setStatus(1);

        String promotionJson = objectMapper.writeValueAsString(promotion);

        mockMvc.perform(put("/api/promotion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(promotionJson))
                .andExpect(status().isOk());
    }

    @Test
    void testDeletePromotion() throws Exception {
        mockMvc.perform(delete("/api/promotion/999"))
                .andExpect(status().isOk());
    }
}
