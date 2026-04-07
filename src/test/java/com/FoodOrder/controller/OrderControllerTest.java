package com.FoodOrder.controller;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.FoodOrder.dto.response.OrderResponse;
import com.FoodOrder.controllers.OrderController;
import com.FoodOrder.dto.request.PlaceOrderRequest;
import com.FoodOrder.dto.response.PlaceOrderResponse;
import com.FoodOrder.exception.GlobalExceptionHandler;
import com.FoodOrder.exception.ResourceNotFoundException;
import com.FoodOrder.service.OrderService;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderController orderController;

    private PlaceOrderRequest validOrderRequest;
    private PlaceOrderResponse placeOrderResponse;
    private OrderResponse orderResponse;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(orderController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules(); // needed for LocalDateTime serialization

        // Standard valid request
        PlaceOrderRequest.OrderItemRequest item1 = new PlaceOrderRequest.OrderItemRequest();
        item1.setItemId(1L);
        item1.setQuantity(2);

        PlaceOrderRequest.OrderItemRequest item2 = new PlaceOrderRequest.OrderItemRequest();
        item2.setItemId(2L);
        item2.setQuantity(1);

        validOrderRequest = new PlaceOrderRequest();
        validOrderRequest.setUserId(1L);
        validOrderRequest.setItems(List.of(item1, item2));

        // Standard place order response
        placeOrderResponse = new PlaceOrderResponse();
        placeOrderResponse.setOrderId(1L);
        placeOrderResponse.setMessage("Order placed successfully");
        placeOrderResponse.setTotalAmount(new BigDecimal("420.00"));

        // Standard order history response
        OrderResponse.OrderItemResponse itemResp1 = new OrderResponse.OrderItemResponse();
        itemResp1.setName("Chicken Biryani");
        itemResp1.setQuantity(2);
        itemResp1.setLineTotal(new BigDecimal("360.00"));

        OrderResponse.OrderItemResponse itemResp2 = new OrderResponse.OrderItemResponse();
        itemResp2.setName("Butter Naan");
        itemResp2.setQuantity(1);
        itemResp2.setLineTotal(new BigDecimal("60.00"));

        orderResponse = new OrderResponse();
        orderResponse.setOrderId(1L);
        orderResponse.setUserName("Vimal");
        orderResponse.setTotalAmount(new BigDecimal("420.00"));
        orderResponse.setOrderedAt(LocalDateTime.now());
        orderResponse.setItems(List.of(itemResp1, itemResp2));
    }

    // ── POST /api/orders — Happy Path ─────────────────────────────────────────

    @Test
    void placeOrder_validRequest_returns201() throws Exception {
        when(orderService.placeOrder(any(PlaceOrderRequest.class))).thenReturn(placeOrderResponse);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validOrderRequest)))
                .andExpect(status().isCreated());
    }

    @Test
    void placeOrder_validRequest_returnsOrderId() throws Exception {
        when(orderService.placeOrder(any())).thenReturn(placeOrderResponse);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validOrderRequest)))
                .andExpect(jsonPath("$.orderId").value(1));
    }

    @Test
    void placeOrder_validRequest_returnsSuccessMessage() throws Exception {
        when(orderService.placeOrder(any())).thenReturn(placeOrderResponse);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validOrderRequest)))
                .andExpect(jsonPath("$.message").value("Order placed successfully"));
    }

    @Test
    void placeOrder_validRequest_returnsTotalAmount() throws Exception {
        when(orderService.placeOrder(any())).thenReturn(placeOrderResponse);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validOrderRequest)))
                .andExpect(jsonPath("$.totalAmount").value(420.00));
    }

    @Test
    void placeOrder_validRequest_serviceCalledOnce() throws Exception {
        when(orderService.placeOrder(any())).thenReturn(placeOrderResponse);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validOrderRequest)))
                .andExpect(status().isCreated());

        verify(orderService, times(1)).placeOrder(any(PlaceOrderRequest.class));
    }

    // ── POST /api/orders — Failure Path ──────────────────────────────────────

    @Test
    void placeOrder_userNotFound_returns404() throws Exception {
        when(orderService.placeOrder(any())).thenThrow(new ResourceNotFoundException("User not found with id: 999"));

        validOrderRequest.setUserId(999L);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validOrderRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found with id: 999"));
    }

    @Test
    void placeOrder_foodItemNotFound_returns404() throws Exception {
        when(orderService.placeOrder(any()))
                .thenThrow(new ResourceNotFoundException("Food item not found with id: 99"));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validOrderRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Food item not found with id: 99"));
    }

    @Test
    void placeOrder_missingUserId_returns400() throws Exception {
        validOrderRequest.setUserId(null);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validOrderRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void placeOrder_emptyItemsList_returns400() throws Exception {
        validOrderRequest.setItems(Collections.emptyList());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validOrderRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void placeOrder_validationFails_serviceNeverCalled() throws Exception {
        validOrderRequest.setUserId(null);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validOrderRequest)))
                .andExpect(status().isBadRequest());

        verify(orderService, never()).placeOrder(any());
    }

    // ── GET /api/orders/user/{userId} — Happy Path ───────────────────────────

    @Test
    void getUserOrders_validUserId_returns200() throws Exception {
        when(orderService.getOrdersByUser(1L)).thenReturn(List.of(orderResponse));

        mockMvc.perform(get("/api/orders/user/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getUserOrders_validUserId_returnsOrderList() throws Exception {
        when(orderService.getOrdersByUser(1L)).thenReturn(List.of(orderResponse));

        mockMvc.perform(get("/api/orders/user/1"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].orderId").value(1))
                .andExpect(jsonPath("$[0].totalAmount").value(420.00));
    }

    @Test
    void getUserOrders_validUserId_itemsIncludedInResponse() throws Exception {
        when(orderService.getOrdersByUser(1L)).thenReturn(List.of(orderResponse));

        mockMvc.perform(get("/api/orders/user/1"))
                .andExpect(jsonPath("$[0].items.length()").value(2))
                .andExpect(jsonPath("$[0].items[0].name").value("Chicken Biryani"))
                .andExpect(jsonPath("$[0].items[1].name").value("Butter Naan"));
    }

    @Test
    void getUserOrders_userHasNoOrders_returnsEmptyArray() throws Exception {
        when(orderService.getOrdersByUser(1L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/orders/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getUserOrders_serviceCalledWithCorrectUserId() throws Exception {
        when(orderService.getOrdersByUser(1L)).thenReturn(List.of(orderResponse));

        mockMvc.perform(get("/api/orders/user/1"))
                .andExpect(status().isOk());

        verify(orderService, times(1)).getOrdersByUser(1L);
    }

    // ── GET /api/orders/user/{userId} — Failure Path ─────────────────────────

    @Test
    void getUserOrders_userNotFound_returns404() throws Exception {
        when(orderService.getOrdersByUser(999L))
                .thenThrow(new ResourceNotFoundException("User not found with id: 999"));

        mockMvc.perform(get("/api/orders/user/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found with id: 999"));
    }
}