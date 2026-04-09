package com.FoodOrder.mapper;

import com.FoodOrder.model.OrderItem;

import java.util.List;

public interface OrderItemMapper {

    void insert(OrderItem orderItem);

    List<OrderItem> findByOrderId(Long orderId);
}