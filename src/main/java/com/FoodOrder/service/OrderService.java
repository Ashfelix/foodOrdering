package com.FoodOrder.service;

import com.FoodOrder.dto.request.UpdateOrderStatusRequest;
import com.FoodOrder.dto.response.OrderResponse;
import com.FoodOrder.dto.response.OrderResponse.OrderItemResponse;
import com.FoodOrder.dto.request.PlaceOrderRequest;
import com.FoodOrder.dto.response.PlaceOrderResponse;
import com.FoodOrder.dto.response.OrderStatusResponse;
import com.FoodOrder.dto.request.AssignKitchenRequest;
//import com.FoodOrder.entity.FoodItem;
//import com.FoodOrder.entity.Order;
//import com.FoodOrder.entity.OrderItem;
//import com.FoodOrder.entity.User;
import com.FoodOrder.enums.OrderStatus;
import com.FoodOrder.mapper.*;
import com.FoodOrder.model.FoodItem;
import com.FoodOrder.model.Order;
import com.FoodOrder.model.OrderItem;
import com.FoodOrder.model.User;
import com.FoodOrder.exception.ResourceNotFoundException;
import com.FoodOrder.repository.FoodItemRepository;
import com.FoodOrder.repository.OrderRepository;
import com.FoodOrder.repository.UserRepository;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


@Service
public class OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserMapper userMapper;
    private final FoodItemMapper foodItemMapper;
    private final KitchenMapper kitchenMapper;

    public OrderService(OrderMapper orderMapper,
                        OrderItemMapper orderItemMapper,
                        UserMapper userMapper,
                        FoodItemMapper foodItemMapper,
                        KitchenMapper kitchenMapper) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.userMapper = userMapper;
        this.foodItemMapper = foodItemMapper;
        this.kitchenMapper = kitchenMapper;
    }

    @Transactional
    public PlaceOrderResponse placeOrder(PlaceOrderRequest request) throws BadRequestException {
        User user = userMapper.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + request.getUserId()));

        // Admins cannot place orders
        if (user.getIsAdmin() == 1) {
            throw new BadRequestException("Admins are not allowed to place orders");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        // Build order shell first to get the generated orderId
        Order order = new Order();
        order.setUserId(user.getUserId());
        order.setTotalAmount(BigDecimal.ZERO); // updated after items calculated
        order.setStatus(OrderStatus.PLACED);
        orderMapper.insert(order); // orderId is now populated via @Options

        // Insert each order item
        for (PlaceOrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            FoodItem foodItem = foodItemMapper.findById(itemRequest.getItemId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Food item not found with id: " + itemRequest.getItemId()));

            BigDecimal lineTotal = foodItem.getPrice()
                    .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getOrderId());
            orderItem.setItemId(foodItem.getItemId());
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setLineTotal(lineTotal);
            orderItemMapper.insert(orderItem);

            totalAmount = totalAmount.add(lineTotal);
        }

        // Update total on the order
        order.setTotalAmount(totalAmount);
        orderMapper.updateStatus(order.getOrderId(), OrderStatus.PLACED); // keeps status, just triggers update path

        // Direct total update
        orderMapper.updateTotal(order.getOrderId(), totalAmount);

        PlaceOrderResponse response = new PlaceOrderResponse();
        response.setOrderId(order.getOrderId());
        response.setMessage("Order placed successfully");
        response.setTotalAmount(totalAmount);
        return response;
    }


    public List<OrderResponse> getOrdersByUser(Long userId) {
        if (!userMapper.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        List<Order> orders = orderMapper.findByUserId(userId);
        List<OrderResponse> result = new ArrayList<>();
        for (Order order : orders) {
            result.add(mapToOrderResponse(order, null));
        }
        return result;
    }


    public OrderStatusResponse getOrderStatus(Long orderId) {
        Order order = orderMapper.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with id: " + orderId));

        OrderStatusResponse response = new OrderStatusResponse();
        response.setOrderId(order.getOrderId());
        response.setStatus(order.getStatus());
        response.setKitchenName(order.getKitchenName());
        return response;
    }


    public List<OrderResponse> getAllOrders() {
        List<Order> orders = orderMapper.findAll();
        List<OrderResponse> result = new ArrayList<>();
        for (Order order : orders) {
            // Fetch user name for admin view
            String userName = userMapper.findById(order.getUserId())
                    .map(User::getName)
                    .orElse("Unknown");
            result.add(mapToOrderResponse(order, userName));
        }
        return result;
    }


    @Transactional
    public void updateOrderStatus(Long orderId, UpdateOrderStatusRequest request) {
        if (!orderMapper.existsById(orderId)) {
            throw new ResourceNotFoundException("Order not found with id: " + orderId);
        }
        orderMapper.updateStatus(orderId, request.getStatus());
    }


    @Transactional
    public void assignKitchen(Long orderId, AssignKitchenRequest request) {
        if (!orderMapper.existsById(orderId)) {
            throw new ResourceNotFoundException("Order not found with id: " + orderId);
        }
        if (!kitchenMapper.findById(request.getKitchenId()).isPresent()) {
            throw new ResourceNotFoundException("Kitchen not found with id: " + request.getKitchenId());
        }
        // Sets kitchen_id and automatically sets status = ASSIGNED
        orderMapper.assignKitchen(orderId, request.getKitchenId());
    }


    private OrderResponse mapToOrderResponse(Order order, String userName) {
        List<OrderItemResponse> itemResponses = new ArrayList<>();
        List<OrderItem> items = orderItemMapper.findByOrderId(order.getOrderId());
        for (OrderItem oi : items) {
            OrderItemResponse itemDto = new OrderItemResponse();
            itemDto.setName(oi.getItemName());
            itemDto.setQuantity(oi.getQuantity());
            itemDto.setLineTotal(oi.getLineTotal());
            itemResponses.add(itemDto);
        }

        OrderResponse response = new OrderResponse();
        response.setOrderId(order.getOrderId());
        response.setUserName(userName);
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus());
        response.setKitchenName(order.getKitchenName());
        response.setOrderedAt(order.getOrderedAt());
        response.setItems(itemResponses);
        return response;
    }
}