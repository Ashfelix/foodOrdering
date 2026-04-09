package com.FoodOrder.mapper;

import com.FoodOrder.model.Order;
import com.FoodOrder.enums.OrderStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OrderMapper {

    void insert(Order order);

    Optional<Order> findById(Long orderId);

    List<Order> findByUserId(Long userId);

    List<Order> findAll();

    int updateStatus(Long orderId, OrderStatus status);

    void updateTotal(Long orderId, BigDecimal totalAmount);

    int assignKitchen(Long orderId, Long kitchenId);

    boolean existsById(Long orderId);
}