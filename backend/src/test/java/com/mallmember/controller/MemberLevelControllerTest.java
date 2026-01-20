package com.mallmember.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mallmember.entity.MemberLevel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 会员等级管理API集成测试
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MemberLevelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetMemberLevelList() throws Exception {
        mockMvc.perform(get("/api/member-level/list")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").exists());
    }

    @Test
    void testGetMemberLevelListWithFilters() throws Exception {
        mockMvc.perform(get("/api/member-level/list")
                        .param("current", "1")
                        .param("size", "10")
                        .param("name", "测试")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetAllActiveLevels() throws Exception {
        mockMvc.perform(get("/api/member-level/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testCreateMemberLevel() throws Exception {
        MemberLevel memberLevel = new MemberLevel();
        memberLevel.setName("测试等级");
        memberLevel.setLevel(5);
        memberLevel.setGrowthPoint(10000);
        memberLevel.setDiscount(new BigDecimal("0.85"));
        memberLevel.setStatus(1);

        String memberLevelJson = objectMapper.writeValueAsString(memberLevel);

        mockMvc.perform(post("/api/member-level")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(memberLevelJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUpdateMemberLevel() throws Exception {
        MemberLevel memberLevel = new MemberLevel();
        memberLevel.setId(1L);
        memberLevel.setName("更新后的等级");
        memberLevel.setStatus(1);

        String memberLevelJson = objectMapper.writeValueAsString(memberLevel);

        mockMvc.perform(put("/api/member-level")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(memberLevelJson))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateMemberLevelStatus() throws Exception {
        mockMvc.perform(put("/api/member-level/1/status")
                        .param("status", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testDeleteMemberLevel() throws Exception {
        mockMvc.perform(delete("/api/member-level/999"))
                .andExpect(status().isOk());
    }
}
