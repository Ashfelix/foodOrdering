package com.FoodOrder.controllers;

import com.FoodOrder.dto.response.OrderResponse;
import com.FoodOrder.service.OrderService;
import jakarta.validation.Valid;
import com.FoodOrder.dto.request.AssignKitchenRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.FoodOrder.dto.request.UpdateOrderStatusRequest;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final OrderService orderService;

    public AdminController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/orders")
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }
    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<Void> updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        orderService.updateOrderStatus(orderId, request);
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/orders/{orderId}/assign")
    public ResponseEntity<Void> assignKitchen(
            @PathVariable Long orderId,
            @Valid @RequestBody AssignKitchenRequest request) {
        orderService.assignKitchen(orderId, request);
        return ResponseEntity.noContent().build();
    }
}