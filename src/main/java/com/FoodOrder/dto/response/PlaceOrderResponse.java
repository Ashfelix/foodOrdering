package com.FoodOrder.dto.response;

import java.math.BigDecimal;

public class PlaceOrderResponse {

    private Long orderId;
    private String message;
    private BigDecimal totalAmount;

    public PlaceOrderResponse() {}

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
}