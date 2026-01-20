package com.mallmember.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mallmember.entity.Brand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 品牌管理API集成测试
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BrandControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetActiveBrands() throws Exception {
        mockMvc.perform(get("/api/brands/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testGetFeaturedBrands() throws Exception {
        mockMvc.perform(get("/api/brands/featured")
                        .param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testGetBrandList() throws Exception {
        mockMvc.perform(get("/api/brands/list")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").exists());
    }

    @Test
    void testCreateAndUpdateBrand() throws Exception {
        Brand brand = new Brand();
        brand.setName("测试品牌");
        brand.setLogo("http://example.com/logo.png");
        brand.setDescription("测试品牌描述");
        brand.setStatus(1);
        brand.setFeatured(0);

        String brandJson = objectMapper.writeValueAsString(brand);

        // 创建品牌
        String response = mockMvc.perform(post("/api/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(brandJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn().getResponse().getContentAsString();

        // 更新品牌
        brand.setName("更新后的品牌");
        String updatedJson = objectMapper.writeValueAsString(brand);

        mockMvc.perform(put("/api/brands/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testDeleteBrand() throws Exception {
        mockMvc.perform(delete("/api/brands/999"))
                .andExpect(status().isOk());
    }
}
