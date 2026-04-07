package com.FoodOrder.service;

import com.FoodOrder.dto.response.OrderResponse;
import com.FoodOrder.dto.response.OrderResponse.OrderItemResponse;
import com.FoodOrder.dto.request.PlaceOrderRequest;
import com.FoodOrder.dto.response.PlaceOrderResponse;
import com.FoodOrder.entity.FoodItem;
import com.FoodOrder.entity.Order;
import com.FoodOrder.entity.OrderItem;
import com.FoodOrder.entity.User;
import com.FoodOrder.exception.ResourceNotFoundException;
import com.FoodOrder.repository.FoodItemRepository;
import com.FoodOrder.repository.OrderRepository;
import com.FoodOrder.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private  OrderRepository orderRepository;
    private  UserRepository userRepository;
    private  FoodItemRepository foodItemRepository;

    public OrderService(OrderRepository orderRepository,
                        UserRepository userRepository,
                        FoodItemRepository foodItemRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.foodItemRepository = foodItemRepository;
    }

    @Transactional
    public PlaceOrderResponse placeOrder(PlaceOrderRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + request.getUserId()));

        Order order = new Order();
        order.setUser(user);
        order.setTotalAmount(BigDecimal.ZERO);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (PlaceOrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            FoodItem foodItem = foodItemRepository.findById(itemRequest.getItemId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Food item not found with id: " + itemRequest.getItemId()));

            BigDecimal lineTotal = foodItem.getPrice()
                    .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setFoodItem(foodItem);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setLineTotal(lineTotal);

            order.getOrderItems().add(orderItem);
            totalAmount = totalAmount.add(lineTotal);
        }

        order.setTotalAmount(totalAmount);
        Order saved = orderRepository.save(order);

        PlaceOrderResponse response = new PlaceOrderResponse();
        response.setOrderId(saved.getOrderId());
        response.setMessage("Order placed successfully");
        response.setTotalAmount(saved.getTotalAmount());
        return response;
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        List<OrderResponse> result = new ArrayList<>();
        for (Order order : orderRepository.findByUserIdWithItems(userId)) {
            result.add(mapToOrderResponse(order));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        List<OrderResponse> result = new ArrayList<>();
        for (Order order : orderRepository.findAllWithItems()) {
            result.add(mapToOrderResponse(order));
        }
        return result;
    }

    // 
    // Private helpers
    // 

    private OrderResponse mapToOrderResponse(Order order) {
        List<OrderItemResponse> itemResponses = new ArrayList<>();
        for (OrderItem oi : order.getOrderItems()) {
            OrderItemResponse itemDto = new OrderItemResponse();
            itemDto.setName(oi.getFoodItem().getName());
            itemDto.setQuantity(oi.getQuantity());
            itemDto.setLineTotal(oi.getLineTotal());
            itemResponses.add(itemDto);
        }

        OrderResponse response = new OrderResponse();
        response.setOrderId(order.getOrderId());
        response.setUserName(order.getUser().getName());
        response.setTotalAmount(order.getTotalAmount());
        response.setOrderedAt(order.getOrderedAt());
        response.setItems(itemResponses);
        return response;
    }
}