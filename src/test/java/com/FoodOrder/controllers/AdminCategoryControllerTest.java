package com.FoodOrder.controllers;

//import com.FoodOrder.controllers.AdminCategoryController;
import com.FoodOrder.dto.request.CategoryRequest;
import com.FoodOrder.dto.response.CategoryResponse;
import com.FoodOrder.exception.GlobalExceptionHandler;
import com.FoodOrder.exception.ResourceNotFoundException;
import com.FoodOrder.service.CategoryService;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AdminCategoryControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private AdminCategoryController controller;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private CategoryResponse category;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        category = new CategoryResponse();
        category.setCategoryId(1L);
        category.setName("Pizza");
    }

    // ─────────────────────────────────────────────
    // ✅ GET ALL
    // ─────────────────────────────────────────────

    @Test
    void getAllCategories_success() throws Exception {
        when(categoryService.getAllCategories()).thenReturn(List.of(category));

        mockMvc.perform(get("/api/admin/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoryId").value(1))
                .andExpect(jsonPath("$[0].name").value("Pizza"));

        verify(categoryService).getAllCategories();
    }

    @Test
    void getAllCategories_emptyList() throws Exception {
        when(categoryService.getAllCategories()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/admin/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ─────────────────────────────────────────────
    // ✅ GET BY ID
    // ─────────────────────────────────────────────

    @Test
    void getCategoryById_success() throws Exception {
        when(categoryService.getCategoryById(1L)).thenReturn(category);

        mockMvc.perform(get("/api/admin/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryId").value(1))
                .andExpect(jsonPath("$.name").value("Pizza"));
    }

    @Test
    void getCategoryById_notFound_returns404() throws Exception {
        when(categoryService.getCategoryById(1L))
                .thenThrow(new ResourceNotFoundException("Category not found"));

        mockMvc.perform(get("/api/admin/categories/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Category not found"));
    }

    // ─────────────────────────────────────────────
    // ✅ CREATE
    // ─────────────────────────────────────────────

    @Test
    void createCategory_success_returns201() throws Exception {
        CategoryRequest request = new CategoryRequest();
        request.setName("Pizza");

        when(categoryService.createCategory(any())).thenReturn(category);

        mockMvc.perform(post("/api/admin/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoryId").value(1))
                .andExpect(jsonPath("$.name").value("Pizza"));

        verify(categoryService).createCategory(any());
    }

    @Test
    void createCategory_invalidRequest_returns400() throws Exception {
        CategoryRequest request = new CategoryRequest();
        // name missing → validation fail if @NotBlank present

        mockMvc.perform(post("/api/admin/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    // ─────────────────────────────────────────────
    // ✅ UPDATE
    // ─────────────────────────────────────────────

    @Test
    void updateCategory_success() throws Exception {
        CategoryRequest request = new CategoryRequest();
        request.setName("Updated Pizza");

        CategoryResponse updated = new CategoryResponse();
        updated.setCategoryId(1L);
        updated.setName("Updated Pizza");

        when(categoryService.updateCategory(eq(1L), any())).thenReturn(updated);

        mockMvc.perform(put("/api/admin/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Pizza"));
    }

    @Test
    void updateCategory_notFound_returns404() throws Exception {
        CategoryRequest request = new CategoryRequest();
        request.setName("Updated");

        when(categoryService.updateCategory(eq(1L), any()))
                .thenThrow(new ResourceNotFoundException("Category not found"));

        mockMvc.perform(put("/api/admin/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Category not found"));
    }

    // ─────────────────────────────────────────────
    // ✅ DELETE
    // ─────────────────────────────────────────────

    @Test
    void deleteCategory_success_returns204() throws Exception {
        mockMvc.perform(delete("/api/admin/categories/1"))
                .andExpect(status().isNoContent());

        verify(categoryService).deleteCategory(1L);
    }

    @Test
    void deleteCategory_notFound_returns404() throws Exception {
        doThrow(new ResourceNotFoundException("Category not found"))
                .when(categoryService).deleteCategory(1L);

        mockMvc.perform(delete("/api/admin/categories/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Category not found"));
    }
}