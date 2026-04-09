package com.FoodOrder.enums;

public enum OrderStatus {
    PLACED,       // order just created by user
    ASSIGNED,     // admin assigned to a kitchen
    PREPARING,    // kitchen is preparing the order
    READY,        // food is ready for delivery
    DELIVERED,    // order delivered to customer
    CANCELLED     // order cancelled
}