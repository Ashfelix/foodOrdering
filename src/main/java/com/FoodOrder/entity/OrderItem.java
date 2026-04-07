package com.FoodOrder.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false, unique = false)
    private FoodItem foodItem;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal lineTotal;

	public Long getOrderItemId() {
		return orderItemId;
	}

	public Order getOrder() {
		return order;
	}

	public FoodItem getFoodItem() {
		return foodItem;
	}

	public Integer getQuantity() {
		return quantity;
	}

	public BigDecimal getLineTotal() {
		return lineTotal;
	}

	public void setOrderItemId(Long orderItemId) {
		this.orderItemId = orderItemId;
	}

	public void setOrder(Order order) {
		this.order = order;
	}

	public void setFoodItem(FoodItem foodItem) {
		this.foodItem = foodItem;
	}

	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}

	public void setLineTotal(BigDecimal lineTotal) {
		this.lineTotal = lineTotal;
	}

	public OrderItem(Long orderItemId, Order order, FoodItem foodItem, Integer quantity, BigDecimal lineTotal) {
		super();
		this.orderItemId = orderItemId;
		this.order = order;
		this.foodItem = foodItem;
		this.quantity = quantity;
		this.lineTotal = lineTotal;
	}

	public OrderItem() {
		super();
	}
}