package com.FoodOrder.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "food_items")
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
public class FoodItem {

    public FoodItem() {
		super();
	}

	public FoodItem(Long itemId, FoodCategory category, String name, String description, BigDecimal price) {
		super();
		this.itemId = itemId;
		this.category = category;
		this.name = name;
		this.description = description;
		this.price = price;
	}

	public Long getItemId() {
		return itemId;
	}

	public FoodCategory getCategory() {
		return category;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setItemId(Long itemId) {
		this.itemId = itemId;
	}

	public void setCategory(FoodCategory category) {
		this.category = category;
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long itemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private FoodCategory category;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
}