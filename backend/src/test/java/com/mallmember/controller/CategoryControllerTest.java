package com.mallmember.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mallmember.entity.Category;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 分类管理API集成测试
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetCategoryList() throws Exception {
        mockMvc.perform(get("/api/category/list")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").exists());
    }

    @Test
    void testGetCategoryTree() throws Exception {
        mockMvc.perform(get("/api/category/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testCreateCategory() throws Exception {
        Category category = new Category();
        category.setName("测试分类");
        category.setParentId(0L);
        category.setSortOrder(0);
        category.setStatus(1);

        String categoryJson = objectMapper.writeValueAsString(category);

        mockMvc.perform(post("/api/category")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUpdateCategory() throws Exception {
        Category category = new Category();
        category.setId(1L);
        category.setName("更新后的分类");
        category.setStatus(1);

        String categoryJson = objectMapper.writeValueAsString(category);

        mockMvc.perform(put("/api/category")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryJson))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateSort() throws Exception {
        Map<String, Object> params = new HashMap<>();
        params.put("id", 1L);
        params.put("sortOrder", 10);

        String paramsJson = objectMapper.writeValueAsString(params);

        mockMvc.perform(put("/api/category/sort")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(paramsJson))
                .andExpect(status().isOk());
    }

    @Test
    void testCheckBeforeDelete() throws Exception {
        mockMvc.perform(get("/api/category/1/check"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.canDelete").exists());
    }
}
