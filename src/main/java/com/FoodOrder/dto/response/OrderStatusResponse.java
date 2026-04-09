package com.FoodOrder.dto.response;

import com.FoodOrder.enums.OrderStatus;

public class OrderStatusResponse {

    private Long orderId;
    private OrderStatus status;
    private String kitchenName;

    public OrderStatusResponse() {}

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public String getKitchenName() { return kitchenName; }
    public void setKitchenName(String kitchenName) { this.kitchenName = kitchenName; }
}