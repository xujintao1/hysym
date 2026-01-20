package com.mallmember.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mallmember.entity.GroupBuying;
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
 * 拼团管理API集成测试
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class GroupBuyingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetGroupBuyingList() throws Exception {
        mockMvc.perform(get("/api/group-buying/list")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").exists());
    }

    @Test
    void testGetGroupBuyingListWithFilters() throws Exception {
        mockMvc.perform(get("/api/group-buying/list")
                        .param("current", "1")
                        .param("size", "10")
                        .param("title", "测试")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testCreateGroupBuying() throws Exception {
        GroupBuying groupBuying = new GroupBuying();
        groupBuying.setTitle("测试拼团");
        groupBuying.setProductId(1L);
        groupBuying.setOriginalPrice(new BigDecimal("100"));
        groupBuying.setGroupPrice(new BigDecimal("80"));
        groupBuying.setMinPeople(3);
        groupBuying.setMaxPeople(10);
        groupBuying.setStartTime(LocalDateTime.now());
        groupBuying.setEndTime(LocalDateTime.now().plusDays(7));
        groupBuying.setStatus(1);

        String groupBuyingJson = objectMapper.writeValueAsString(groupBuying);

        mockMvc.perform(post("/api/group-buying")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(groupBuyingJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUpdateGroupBuying() throws Exception {
        GroupBuying groupBuying = new GroupBuying();
        groupBuying.setId(1L);
        groupBuying.setTitle("更新后的拼团");
        groupBuying.setStatus(1);

        String groupBuyingJson = objectMapper.writeValueAsString(groupBuying);

        mockMvc.perform(put("/api/group-buying")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(groupBuyingJson))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateGroupBuyingStatus() throws Exception {
        mockMvc.perform(put("/api/group-buying/1/status")
                        .param("status", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testDeleteGroupBuying() throws Exception {
        mockMvc.perform(delete("/api/group-buying/999"))
                .andExpect(status().isOk());
    }
}
