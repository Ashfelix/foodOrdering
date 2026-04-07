package com.FoodOrder.controller;

import com.FoodOrder.controllers.AdminController;
import com.FoodOrder.dto.response.OrderResponse;
import com.FoodOrder.exception.GlobalExceptionHandler;
import com.FoodOrder.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    private MockMvc mockMvc;

    @Mock
    private OrderService orderService;

    @InjectMocks
    private AdminController adminController;

    private OrderResponse vimalOrder;
    private OrderResponse priyaOrder;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(adminController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        OrderResponse.OrderItemResponse item1 = new OrderResponse.OrderItemResponse();
        item1.setName("Chicken Biryani");
        item1.setQuantity(2);
        item1.setLineTotal(new BigDecimal("360.00"));

        vimalOrder = new OrderResponse();
        vimalOrder.setOrderId(1L);
        vimalOrder.setUserName("Vimal");
        vimalOrder.setTotalAmount(new BigDecimal("360.00"));
        vimalOrder.setOrderedAt(LocalDateTime.now());
        vimalOrder.setItems(List.of(item1));

        OrderResponse.OrderItemResponse item2 = new OrderResponse.OrderItemResponse();
        item2.setName("Margherita Pizza");
        item2.setQuantity(1);
        item2.setLineTotal(new BigDecimal("250.00"));

        priyaOrder = new OrderResponse();
        priyaOrder.setOrderId(2L);
        priyaOrder.setUserName("Priya");
        priyaOrder.setTotalAmount(new BigDecimal("250.00"));
        priyaOrder.setOrderedAt(LocalDateTime.now());
        priyaOrder.setItems(List.of(item2));
    }

    @Test
    void getAllOrders_ordersExist_returns200() throws Exception {
        when(orderService.getAllOrders()).thenReturn(List.of(vimalOrder, priyaOrder));

        mockMvc.perform(get("/api/admin/orders"))
                .andExpect(status().isOk());
    }

    @Test
    void getAllOrders_ordersExist_returnsBothOrders() throws Exception {
        when(orderService.getAllOrders()).thenReturn(List.of(vimalOrder, priyaOrder));

        mockMvc.perform(get("/api/admin/orders"))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getAllOrders_responseContainsUserNames() throws Exception {
        when(orderService.getAllOrders()).thenReturn(List.of(vimalOrder, priyaOrder));

        mockMvc.perform(get("/api/admin/orders"))
                .andExpect(jsonPath("$[0].userName").value("Vimal"))
                .andExpect(jsonPath("$[1].userName").value("Priya"));
    }

    @Test
    void getAllOrders_responseContainsOrderDetails() throws Exception {
        when(orderService.getAllOrders()).thenReturn(List.of(vimalOrder));

        mockMvc.perform(get("/api/admin/orders"))
                .andExpect(jsonPath("$[0].orderId").value(1))
                .andExpect(jsonPath("$[0].totalAmount").value(360.00))
                .andExpect(jsonPath("$[0].items.length()").value(1))
                .andExpect(jsonPath("$[0].items[0].name").value("Chicken Biryani"));
    }

    @Test
    void getAllOrders_serviceCalledExactlyOnce() throws Exception {
        when(orderService.getAllOrders()).thenReturn(List.of(vimalOrder));

        mockMvc.perform(get("/api/admin/orders"))
                .andExpect(status().isOk());

        verify(orderService, times(1)).getAllOrders();
    }

    @Test
    void getAllOrders_responseContainsItemQuantities() throws Exception {
        when(orderService.getAllOrders()).thenReturn(List.of(vimalOrder));

        mockMvc.perform(get("/api/admin/orders"))
                .andExpect(jsonPath("$[0].items[0].quantity").value(2))
                .andExpect(jsonPath("$[0].items[0].lineTotal").value(360.00));
    }

    @Test
    void getAllOrders_noOrders_returns200WithEmptyArray() throws Exception {
        when(orderService.getAllOrders()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/admin/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getAllOrders_singleOrder_arrayHasOneElement() throws Exception {
        when(orderService.getAllOrders()).thenReturn(List.of(vimalOrder));

        mockMvc.perform(get("/api/admin/orders"))
                .andExpect(jsonPath("$.length()").value(1));
    }
}