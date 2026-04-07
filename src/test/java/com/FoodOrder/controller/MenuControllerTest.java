package com.FoodOrder.controller;

import com.FoodOrder.controllers.MenuController;
import com.FoodOrder.dto.response.MenuItemResponse;
import com.FoodOrder.exception.GlobalExceptionHandler;
import com.FoodOrder.service.MenuService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class MenuControllerTest {

    private MockMvc mockMvc;

    @Mock
    private MenuService menuService;

    @InjectMocks
    private MenuController menuController;

    private MenuItemResponse chickenBiryaniResponse;
    private MenuItemResponse margheritaResponse;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(menuController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        chickenBiryaniResponse = new MenuItemResponse();
        chickenBiryaniResponse.setItemId(1L);
        chickenBiryaniResponse.setCategoryId(1L);
        chickenBiryaniResponse.setCategoryName("Biryani");
        chickenBiryaniResponse.setName("Chicken Biryani");
        chickenBiryaniResponse.setDescription("Hyderabadi style biryani");
        chickenBiryaniResponse.setPrice(new BigDecimal("180.00"));

        margheritaResponse = new MenuItemResponse();
        margheritaResponse.setItemId(2L);
        margheritaResponse.setCategoryId(2L);
        margheritaResponse.setCategoryName("Pizza");
        margheritaResponse.setName("Margherita Pizza");
        margheritaResponse.setDescription("Classic cheese pizza");
        margheritaResponse.setPrice(new BigDecimal("250.00"));
    }

    // ── Happy Path ────────────────────────────────────────────────────────────

    @Test
    void getMenu_itemsExist_returns200() throws Exception {
        when(menuService.getAllMenuItems()).thenReturn(List.of(chickenBiryaniResponse, margheritaResponse));

        mockMvc.perform(get("/api/menu"))
                .andExpect(status().isOk());
    }

    @Test
    void getMenu_itemsExist_returnsJsonArray() throws Exception {
        when(menuService.getAllMenuItems()).thenReturn(List.of(chickenBiryaniResponse, margheritaResponse));

        mockMvc.perform(get("/api/menu"))
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getMenu_firstItem_allFieldsPresent() throws Exception {
        when(menuService.getAllMenuItems()).thenReturn(List.of(chickenBiryaniResponse));

        mockMvc.perform(get("/api/menu"))
                .andExpect(jsonPath("$[0].itemId").value(1))
                .andExpect(jsonPath("$[0].categoryId").value(1))
                .andExpect(jsonPath("$[0].categoryName").value("Biryani"))
                .andExpect(jsonPath("$[0].name").value("Chicken Biryani"))
                .andExpect(jsonPath("$[0].description").value("Hyderabadi style biryani"))
                .andExpect(jsonPath("$[0].price").value(180.00));
    }

    @Test
    void getMenu_multipleItems_eachItemHasCorrectCategory() throws Exception {
        when(menuService.getAllMenuItems()).thenReturn(List.of(chickenBiryaniResponse, margheritaResponse));

        mockMvc.perform(get("/api/menu"))
                .andExpect(jsonPath("$[0].categoryName").value("Biryani"))
                .andExpect(jsonPath("$[1].categoryName").value("Pizza"));
    }

    @Test
    void getMenu_serviceCalledExactlyOnce() throws Exception {
        when(menuService.getAllMenuItems()).thenReturn(List.of(chickenBiryaniResponse));

        mockMvc.perform(get("/api/menu"))
                .andExpect(status().isOk());

        verify(menuService, times(1)).getAllMenuItems();
    }

    // ── Edge Cases ────────────────────────────────────────────────────────────

    @Test
    void getMenu_noItemsInDb_returns200WithEmptyArray() throws Exception {
        when(menuService.getAllMenuItems()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/menu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getMenu_singleItem_arrayHasOneElement() throws Exception {
        when(menuService.getAllMenuItems()).thenReturn(List.of(chickenBiryaniResponse));

        mockMvc.perform(get("/api/menu"))
                .andExpect(jsonPath("$.length()").value(1));
    }
}