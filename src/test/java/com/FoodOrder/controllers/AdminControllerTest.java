package com.FoodOrder.controllers;

import com.FoodOrder.controllers.AdminController;
import com.FoodOrder.dto.request.AssignKitchenRequest;
import com.FoodOrder.dto.request.UpdateOrderStatusRequest;
import com.FoodOrder.dto.response.OrderResponse;
import com.FoodOrder.enums.OrderStatus;
import com.FoodOrder.exception.GlobalExceptionHandler;
import com.FoodOrder.exception.ResourceNotFoundException;
import com.FoodOrder.service.OrderService;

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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    private MockMvc mockMvc;

    @Mock
    private OrderService orderService;

    @InjectMocks
    private AdminController adminController;

    private ObjectMapper objectMapper = new ObjectMapper();

    private OrderResponse vimalOrder;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(adminController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        OrderResponse.OrderItemResponse item = new OrderResponse.OrderItemResponse();
        item.setName("Chicken Biryani");
        item.setQuantity(2);
        item.setLineTotal(new BigDecimal("360.00"));

        vimalOrder = new OrderResponse();
        vimalOrder.setOrderId(1L);
        vimalOrder.setUserName("Vimal");
        vimalOrder.setTotalAmount(new BigDecimal("360.00"));
        vimalOrder.setOrderedAt(LocalDateTime.now());
        vimalOrder.setItems(List.of(item));
    }

    // ─────────────────────────────────────────────
    // ✅ GET /orders
    // ─────────────────────────────────────────────

    @Test
    void getAllOrders_success() throws Exception {
        when(orderService.getAllOrders()).thenReturn(List.of(vimalOrder));

        mockMvc.perform(get("/api/admin/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userName").value("Vimal"));

        verify(orderService).getAllOrders();
    }

    @Test
    void getAllOrders_emptyList() throws Exception {
        when(orderService.getAllOrders()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/admin/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ─────────────────────────────────────────────
    // ✅ PUT /orders/{id}/status
    // ─────────────────────────────────────────────

    @Test
    void updateOrderStatus_validRequest_returns204() throws Exception {
        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus(OrderStatus.
                PLACED);

        mockMvc.perform(put("/api/admin/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNoContent());

        verify(orderService).updateOrderStatus(eq(1L), any());
    }

    @Test
    void updateOrderStatus_orderNotFound_returns404() throws Exception {
        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus(OrderStatus.PLACED);

        doThrow(new ResourceNotFoundException("Order not found"))
                .when(orderService).updateOrderStatus(eq(1L), any());

        mockMvc.perform(put("/api/admin/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Order not found"));
    }

    // ─────────────────────────────────────────────
    // ✅ PUT /orders/{id}/assign
    // ─────────────────────────────────────────────

    @Test
    void assignKitchen_validRequest_returns204() throws Exception {
        AssignKitchenRequest request = new AssignKitchenRequest();
        request.setKitchenId(5L);

        mockMvc.perform(put("/api/admin/orders/1/assign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNoContent());

        verify(orderService).assignKitchen(eq(1L), any());
    }

    @Test
    void assignKitchen_kitchenNotFound_returns404() throws Exception {
        AssignKitchenRequest request = new AssignKitchenRequest();
        request.setKitchenId(5L);

        doThrow(new ResourceNotFoundException("Kitchen not found"))
                .when(orderService).assignKitchen(eq(1L), any());

        mockMvc.perform(put("/api/admin/orders/1/assign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Kitchen not found"));
    }

    // ─────────────────────────────────────────────
    // ⚠️ Validation Test (if @Valid annotations exist)
    // ─────────────────────────────────────────────

    @Test
    void updateOrderStatus_invalidBody_returns400() throws Exception {
        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        // assuming status is required and left null

        mockMvc.perform(put("/api/admin/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}