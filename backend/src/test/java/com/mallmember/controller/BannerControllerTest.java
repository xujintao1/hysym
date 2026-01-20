package com.mallmember.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mallmember.entity.Banner;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 轮播图管理API集成测试
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BannerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetBannerList() throws Exception {
        mockMvc.perform(get("/api/banner/list")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").exists());
    }

    @Test
    void testGetActiveBanners() throws Exception {
        mockMvc.perform(get("/api/banner/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testCreateBanner() throws Exception {
        Banner banner = new Banner();
        banner.setTitle("测试轮播图");
        banner.setImageUrl("http://example.com/banner.jpg");
        banner.setLinkUrl("http://example.com");
        banner.setSortOrder(1);
        banner.setStatus(1);

        String bannerJson = objectMapper.writeValueAsString(banner);

        mockMvc.perform(post("/api/banner")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bannerJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUpdateBanner() throws Exception {
        Banner banner = new Banner();
        banner.setId(1L);
        banner.setTitle("更新后的轮播图");
        banner.setImageUrl("http://example.com/banner-updated.jpg");
        banner.setStatus(1);

        String bannerJson = objectMapper.writeValueAsString(banner);

        mockMvc.perform(put("/api/banner")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bannerJson))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateBannerStatus() throws Exception {
        mockMvc.perform(put("/api/banner/1/status")
                        .param("status", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUpdateSortOrder() throws Exception {
        List<Long> ids = Arrays.asList(1L, 2L, 3L);
        String idsJson = objectMapper.writeValueAsString(ids);

        mockMvc.perform(put("/api/banner/sort")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(idsJson))
                .andExpect(status().isOk());
    }

    @Test
    void testDeleteBanner() throws Exception {
        mockMvc.perform(delete("/api/banner/999"))
                .andExpect(status().isOk());
    }
}
