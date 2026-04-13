package com.FoodOrder.service;

import com.FoodOrder.dto.request.*;
import com.FoodOrder.dto.response.*;
import com.FoodOrder.enums.OrderStatus;
import com.FoodOrder.exception.ResourceNotFoundException;
import com.FoodOrder.mapper.*;
import com.FoodOrder.model.*;

import org.apache.coyote.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderMapper orderMapper;
    @Mock private OrderItemMapper orderItemMapper;
    @Mock private UserMapper userMapper;
    @Mock private FoodItemMapper foodItemMapper;
    @Mock private KitchenMapper kitchenMapper;

    @InjectMocks
    private OrderService orderService;

    private User user;
    private FoodItem foodItem;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setUserId(1L);
        user.setName("User");
        user.setIsAdmin(0);

        foodItem = new FoodItem();
        foodItem.setItemId(100L);
        foodItem.setPrice(BigDecimal.valueOf(100));
    }

    // ─────────────────────────────────────────────
    // ✅ placeOrder
    // ─────────────────────────────────────────────

    @Test
    void placeOrder_validRequest_success() throws Exception {
        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setUserId(1L);

        PlaceOrderRequest.OrderItemRequest itemReq = new PlaceOrderRequest.OrderItemRequest();
        itemReq.setItemId(100L);
        itemReq.setQuantity(2);

        request.setItems(List.of(itemReq));

        when(userMapper.findById(1L)).thenReturn(Optional.of(user));
        when(foodItemMapper.findById(100L)).thenReturn(Optional.of(foodItem));

        // simulate DB setting orderId
        doAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setOrderId(10L);
            return null;
        }).when(orderMapper).insert(any(Order.class));

        PlaceOrderResponse response = orderService.placeOrder(request);

        assertNotNull(response);
        assertEquals(10L, response.getOrderId());
        assertEquals(BigDecimal.valueOf(200), response.getTotalAmount());

        verify(orderMapper).insert(any(Order.class));
        verify(orderItemMapper).insert(any(OrderItem.class));
        verify(orderMapper).updateTotal(eq(10L), eq(BigDecimal.valueOf(200)));
    }

    @Test
    void placeOrder_adminUser_throwsException() {
        user.setIsAdmin(1);

        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setUserId(1L);

        when(userMapper.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(BadRequestException.class,
                () -> orderService.placeOrder(request));
    }

    @Test
    void placeOrder_userNotFound_throwsException() {
        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setUserId(99L);

        when(userMapper.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.placeOrder(request));
    }

    @Test
    void placeOrder_foodItemNotFound_throwsException() {
        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setUserId(1L);

        PlaceOrderRequest.OrderItemRequest itemReq = new PlaceOrderRequest.OrderItemRequest();
        itemReq.setItemId(999L);
        itemReq.setQuantity(1);

        request.setItems(List.of(itemReq));

        when(userMapper.findById(1L)).thenReturn(Optional.of(user));
        when(foodItemMapper.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.placeOrder(request));
    }

    // ─────────────────────────────────────────────
    // ✅ getOrdersByUser
    // ─────────────────────────────────────────────

    @Test
    void getOrdersByUser_validUser_returnsOrders() {
        when(userMapper.existsById(1L)).thenReturn(true);

        Order order = new Order();
        order.setOrderId(1L);

        when(orderMapper.findByUserId(1L)).thenReturn(List.of(order));
        when(orderItemMapper.findByOrderId(1L)).thenReturn(new ArrayList<>());

        List<OrderResponse> result = orderService.getOrdersByUser(1L);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getOrderId());
    }

    @Test
    void getOrdersByUser_userNotFound_throwsException() {
        when(userMapper.existsById(1L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.getOrdersByUser(1L));
    }

    // ─────────────────────────────────────────────
    // ✅ getOrderStatus
    // ─────────────────────────────────────────────

    @Test
    void getOrderStatus_validOrder_returnsStatus() {
        Order order = new Order();
        order.setOrderId(1L);
        order.setStatus(OrderStatus.PLACED);
        order.setKitchenName("Kitchen A");

        when(orderMapper.findById(1L)).thenReturn(Optional.of(order));

        OrderStatusResponse res = orderService.getOrderStatus(1L);

        assertEquals(OrderStatus.PLACED, res.getStatus());
        assertEquals("Kitchen A", res.getKitchenName());
    }

    @Test
    void getOrderStatus_notFound_throwsException() {
        when(orderMapper.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.getOrderStatus(1L));
    }

    // ─────────────────────────────────────────────
    // ✅ getAllOrders
    // ─────────────────────────────────────────────

    @Test
    void getAllOrders_returnsOrdersWithUserNames() {
        Order order = new Order();
        order.setOrderId(1L);
        order.setUserId(1L);

        when(orderMapper.findAll()).thenReturn(List.of(order));
        when(userMapper.findById(1L)).thenReturn(Optional.of(user));
        when(orderItemMapper.findByOrderId(1L)).thenReturn(new ArrayList<>());

        List<OrderResponse> result = orderService.getAllOrders();

        assertEquals(1, result.size());
        assertEquals("User", result.get(0).getUserName());
    }

    // ─────────────────────────────────────────────
    // ✅ updateOrderStatus
    // ─────────────────────────────────────────────

    @Test
    void updateOrderStatus_valid_updatesSuccessfully() {
        when(orderMapper.existsById(1L)).thenReturn(true);

        UpdateOrderStatusRequest req = new UpdateOrderStatusRequest();
        req.setStatus(OrderStatus.PLACED);

        orderService.updateOrderStatus(1L, req);

        verify(orderMapper).updateStatus(1L, OrderStatus.PLACED);
    }

    @Test
    void updateOrderStatus_notFound_throwsException() {
        when(orderMapper.existsById(1L)).thenReturn(false);

        UpdateOrderStatusRequest req = new UpdateOrderStatusRequest();

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.updateOrderStatus(1L, req));
    }

    // ─────────────────────────────────────────────
    // ✅ assignKitchen
    // ─────────────────────────────────────────────
    private Kitchen createKitchen(Long id) {
        Kitchen k = new Kitchen();
        k.setKitchenId(id);
        return k;
    }
    @Test
    void assignKitchen_valid_success() {
        when(orderMapper.existsById(1L)).thenReturn(true);
        when(kitchenMapper.findById(5L))
                .thenReturn(Optional.of(createKitchen(5L))); // dummy

        AssignKitchenRequest req = new AssignKitchenRequest();
        req.setKitchenId(5L);

        orderService.assignKitchen(1L, req);

        verify(orderMapper).assignKitchen(1L, 5L);
    }

    @Test
    void assignKitchen_kitchenNotFound_throwsException() {
        when(orderMapper.existsById(1L)).thenReturn(true);
        when(kitchenMapper.findById(5L)).thenReturn(Optional.empty());

        AssignKitchenRequest req = new AssignKitchenRequest();
        req.setKitchenId(5L);

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.assignKitchen(1L, req));
    }
}