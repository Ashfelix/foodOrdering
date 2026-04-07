package com.FoodOrder.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "food_categories")
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
public class FoodCategory {

    public FoodCategory() {
		super();
	}

	public FoodCategory(Long categoryId, String name) {
		super();
		this.categoryId = categoryId;
		this.name = name;
	}

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long categoryId;

    @Column(nullable = false, length = 100)
    private String name;

	public Long getCategoryId() {
		return categoryId;
	}

	public String getName() {
		return name;
	}

	public void setCategoryId(Long categoryId) {
		this.categoryId = categoryId;
	}

	public void setName(String name) {
		this.name = name;
	}
}