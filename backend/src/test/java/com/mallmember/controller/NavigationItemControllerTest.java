package com.mallmember.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mallmember.entity.NavigationItem;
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
 * 导航管理API集成测试
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class NavigationItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetNavigationList() throws Exception {
        mockMvc.perform(get("/api/navigation/list")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").exists());
    }

    @Test
    void testGetNavigationListWithFilters() throws Exception {
        mockMvc.perform(get("/api/navigation/list")
                        .param("current", "1")
                        .param("size", "10")
                        .param("title", "测试")
                        .param("position", "TOP")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetActiveNavigationByPosition() throws Exception {
        mockMvc.perform(get("/api/navigation/active")
                        .param("position", "TOP"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testCreateNavigation() throws Exception {
        NavigationItem navigation = new NavigationItem();
        navigation.setTitle("测试导航");
        navigation.setUrl("/test");
        navigation.setPosition("TOP");
        navigation.setSortOrder(1);
        navigation.setStatus(1);

        String navigationJson = objectMapper.writeValueAsString(navigation);

        mockMvc.perform(post("/api/navigation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(navigationJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUpdateNavigation() throws Exception {
        NavigationItem navigation = new NavigationItem();
        navigation.setId(1L);
        navigation.setTitle("更新后的导航");
        navigation.setStatus(1);

        String navigationJson = objectMapper.writeValueAsString(navigation);

        mockMvc.perform(put("/api/navigation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(navigationJson))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateNavigationStatus() throws Exception {
        mockMvc.perform(put("/api/navigation/1/status")
                        .param("status", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testDeleteNavigation() throws Exception {
        mockMvc.perform(delete("/api/navigation/999"))
                .andExpect(status().isOk());
    }
}
