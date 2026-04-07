package com.FoodOrder.service;

import com.FoodOrder.dto.response.OrderResponse;
import com.FoodOrder.dto.request.PlaceOrderRequest;
import com.FoodOrder.dto.response.PlaceOrderResponse;
import com.FoodOrder.entity.*;
import com.FoodOrder.exception.ResourceNotFoundException;
import com.FoodOrder.repository.FoodItemRepository;
import com.FoodOrder.repository.OrderRepository;
import com.FoodOrder.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FoodItemRepository foodItemRepository;

    @InjectMocks
    private OrderService orderService;

    private User user;
    private FoodCategory category;
    private FoodItem chickenBiryani;
    private FoodItem butterNaan;
    private PlaceOrderRequest orderRequest;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setUserId(1L);
        user.setName("Vimal");
        user.setEmail("vimal@food.com");
        user.setPassword("pass123");
        user.setIsAdmin(0);

        category = new FoodCategory();
        category.setCategoryId(1L);
        category.setName("Biryani");

        chickenBiryani = new FoodItem();
        chickenBiryani.setItemId(1L);
        chickenBiryani.setCategory(category);
        chickenBiryani.setName("Chicken Biryani");
        chickenBiryani.setPrice(new BigDecimal("180.00"));

        butterNaan = new FoodItem();
        butterNaan.setItemId(2L);
        butterNaan.setCategory(category);
        butterNaan.setName("Butter Naan");
        butterNaan.setPrice(new BigDecimal("60.00"));

        // Build a standard order request: 2x Chicken Biryani + 1x Butter Naan
        PlaceOrderRequest.OrderItemRequest item1 = new PlaceOrderRequest.OrderItemRequest();
        item1.setItemId(1L);
        item1.setQuantity(2);

        PlaceOrderRequest.OrderItemRequest item2 = new PlaceOrderRequest.OrderItemRequest();
        item2.setItemId(2L);
        item2.setQuantity(1);

        orderRequest = new PlaceOrderRequest();
        orderRequest.setUserId(1L);
        orderRequest.setItems(List.of(item1, item2));
    }

    // ─── Helper — builds a saved Order with items already attached ────────────
    private Order buildSavedOrder() {
        OrderItem oi1 = new OrderItem();
        oi1.setFoodItem(chickenBiryani);
        oi1.setQuantity(2);
        oi1.setLineTotal(new BigDecimal("360.00"));

        OrderItem oi2 = new OrderItem();
        oi2.setFoodItem(butterNaan);
        oi2.setQuantity(1);
        oi2.setLineTotal(new BigDecimal("60.00"));

        Order order = new Order();
        order.setOrderId(1L);
        order.setUser(user);
        order.setTotalAmount(new BigDecimal("420.00"));
        order.setOrderedAt(LocalDateTime.now());
        order.getOrderItems().add(oi1);
        order.getOrderItems().add(oi2);
        oi1.setOrder(order);
        oi2.setOrder(order);
        return order;
    }

    // ── placeOrder — Happy Path ───────────────────────────────────────────────

    @Test
    void placeOrder_validRequest_returnsSuccessResponse() {
        Order saved = buildSavedOrder();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(foodItemRepository.findById(1L)).thenReturn(Optional.of(chickenBiryani));
        when(foodItemRepository.findById(2L)).thenReturn(Optional.of(butterNaan));
        when(orderRepository.save(any(Order.class))).thenReturn(saved);

        PlaceOrderResponse response = orderService.placeOrder(orderRequest);

        assertNotNull(response);
        assertEquals(1L, response.getOrderId());
        assertEquals("Order placed successfully", response.getMessage());
    }

    @Test
    void placeOrder_validRequest_totalAmountCalculatedCorrectly() {
        // 2 x 180.00 + 1 x 60.00 = 420.00
        Order saved = buildSavedOrder();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(foodItemRepository.findById(1L)).thenReturn(Optional.of(chickenBiryani));
        when(foodItemRepository.findById(2L)).thenReturn(Optional.of(butterNaan));
        when(orderRepository.save(any(Order.class))).thenReturn(saved);

        PlaceOrderResponse response = orderService.placeOrder(orderRequest);

        assertEquals(new BigDecimal("420.00"), response.getTotalAmount());
    }

    @Test
    void placeOrder_validRequest_orderSavedToRepository() {
        Order saved = buildSavedOrder();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(foodItemRepository.findById(1L)).thenReturn(Optional.of(chickenBiryani));
        when(foodItemRepository.findById(2L)).thenReturn(Optional.of(butterNaan));
        when(orderRepository.save(any(Order.class))).thenReturn(saved);

        orderService.placeOrder(orderRequest);

        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void placeOrder_validRequest_orderHasCorrectUser() {
        Order saved = buildSavedOrder();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(foodItemRepository.findById(1L)).thenReturn(Optional.of(chickenBiryani));
        when(foodItemRepository.findById(2L)).thenReturn(Optional.of(butterNaan));
        when(orderRepository.save(any(Order.class))).thenReturn(saved);

        // Capture the actual Order passed to save()
        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        orderService.placeOrder(orderRequest);
        verify(orderRepository).save(captor.capture());

        Order capturedOrder = captor.getValue();
        assertEquals(user, capturedOrder.getUser());
    }

    @Test
    void placeOrder_twoItems_orderHasTwoOrderItems() {
        Order saved = buildSavedOrder();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(foodItemRepository.findById(1L)).thenReturn(Optional.of(chickenBiryani));
        when(foodItemRepository.findById(2L)).thenReturn(Optional.of(butterNaan));
        when(orderRepository.save(any(Order.class))).thenReturn(saved);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        orderService.placeOrder(orderRequest);
        verify(orderRepository).save(captor.capture());

        assertEquals(2, captor.getValue().getOrderItems().size());
    }

    @Test
    void placeOrder_singleItem_totalIsItemPriceTimesQuantity() {
        PlaceOrderRequest.OrderItemRequest singleItem = new PlaceOrderRequest.OrderItemRequest();
        singleItem.setItemId(1L);
        singleItem.setQuantity(3);  // 3 x 180 = 540

        PlaceOrderRequest singleItemRequest = new PlaceOrderRequest();
        singleItemRequest.setUserId(1L);
        singleItemRequest.setItems(List.of(singleItem));

        Order saved = new Order();
        saved.setOrderId(2L);
        saved.setUser(user);
        saved.setTotalAmount(new BigDecimal("540.00"));
        saved.setOrderedAt(LocalDateTime.now());

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(foodItemRepository.findById(1L)).thenReturn(Optional.of(chickenBiryani));
        when(orderRepository.save(any(Order.class))).thenReturn(saved);

        PlaceOrderResponse response = orderService.placeOrder(singleItemRequest);

        assertEquals(new BigDecimal("540.00"), response.getTotalAmount());
    }

    // ── placeOrder — Failure Path ─────────────────────────────────────────────

    @Test
    void placeOrder_userNotFound_throwsResourceNotFoundException() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        orderRequest.setUserId(999L);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> orderService.placeOrder(orderRequest));

        assertTrue(ex.getMessage().contains("999"));
    }

    @Test
    void placeOrder_userNotFound_orderNeverSaved() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        orderRequest.setUserId(999L);

        assertThrows(ResourceNotFoundException.class, () -> orderService.placeOrder(orderRequest));

        verify(orderRepository, never()).save(any());
    }

    @Test
    void placeOrder_foodItemNotFound_throwsResourceNotFoundException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(foodItemRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.placeOrder(orderRequest));
    }

    @Test
    void placeOrder_foodItemNotFound_orderNeverSaved() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(foodItemRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.placeOrder(orderRequest));

        verify(orderRepository, never()).save(any());
    }

    // ── getOrdersByUser — Happy Path ──────────────────────────────────────────

    @Test
    void getOrdersByUser_userExists_returnsListOfOrders() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(orderRepository.findByUserIdWithItems(1L)).thenReturn(List.of(buildSavedOrder()));

        List<OrderResponse> result = orderService.getOrdersByUser(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void getOrdersByUser_userExists_responseFieldsMappedCorrectly() {
        Order order = buildSavedOrder();
        when(userRepository.existsById(1L)).thenReturn(true);
        when(orderRepository.findByUserIdWithItems(1L)).thenReturn(List.of(order));

        List<OrderResponse> result = orderService.getOrdersByUser(1L);

        OrderResponse response = result.get(0);
        assertEquals(1L, response.getOrderId());
        assertEquals("Vimal", response.getUserName());
        assertEquals(new BigDecimal("420.00"), response.getTotalAmount());
        assertNotNull(response.getOrderedAt());
    }

    @Test
    void getOrdersByUser_orderHasTwoItems_responseContainsTwoItems() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(orderRepository.findByUserIdWithItems(1L)).thenReturn(List.of(buildSavedOrder()));

        List<OrderResponse> result = orderService.getOrdersByUser(1L);

        assertEquals(2, result.get(0).getItems().size());
    }

    @Test
    void getOrdersByUser_userHasNoOrders_returnsEmptyList() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(orderRepository.findByUserIdWithItems(1L)).thenReturn(Collections.emptyList());

        List<OrderResponse> result = orderService.getOrdersByUser(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getOrdersByUser_itemLineTotalsMappedCorrectly() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(orderRepository.findByUserIdWithItems(1L)).thenReturn(List.of(buildSavedOrder()));

        List<OrderResponse> result = orderService.getOrdersByUser(1L);

        List<OrderResponse.OrderItemResponse> items = result.get(0).getItems();
        assertEquals(new BigDecimal("360.00"), items.get(0).getLineTotal());
        assertEquals(new BigDecimal("60.00"), items.get(1).getLineTotal());
    }

    // ── getOrdersByUser — Failure Path ────────────────────────────────────────

    @Test
    void getOrdersByUser_userNotFound_throwsResourceNotFoundException() {
        when(userRepository.existsById(999L)).thenReturn(false);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> orderService.getOrdersByUser(999L));

        assertTrue(ex.getMessage().contains("999"));
    }

    @Test
    void getOrdersByUser_userNotFound_repositoryNeverQueried() {
        when(userRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> orderService.getOrdersByUser(999L));

        verify(orderRepository, never()).findByUserIdWithItems(any());
    }

    // ── getAllOrders — Happy Path ──────────────────────────────────────────────

    @Test
    void getAllOrders_ordersExist_returnsAllOrders() {
        when(orderRepository.findAllWithItems()).thenReturn(List.of(buildSavedOrder()));

        List<OrderResponse> result = orderService.getAllOrders();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void getAllOrders_ordersExist_userNameIncludedInResponse() {
        when(orderRepository.findAllWithItems()).thenReturn(List.of(buildSavedOrder()));

        List<OrderResponse> result = orderService.getAllOrders();

        assertEquals("Vimal", result.get(0).getUserName());
    }

    @Test
    void getAllOrders_noOrders_returnsEmptyList() {
        when(orderRepository.findAllWithItems()).thenReturn(Collections.emptyList());

        List<OrderResponse> result = orderService.getAllOrders();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getAllOrders_repositoryCalledExactlyOnce() {
        when(orderRepository.findAllWithItems()).thenReturn(Collections.emptyList());

        orderService.getAllOrders();

        verify(orderRepository, times(1)).findAllWithItems();
    }

    @Test
    void getAllOrders_multipleOrders_allReturned() {
        Order order1 = buildSavedOrder();
        Order order2 = buildSavedOrder();
        order2.setOrderId(2L);

        when(orderRepository.findAllWithItems()).thenReturn(List.of(order1, order2));

        List<OrderResponse> result = orderService.getAllOrders();

        assertEquals(2, result.size());
    }
}