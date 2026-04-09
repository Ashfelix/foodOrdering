package com.FoodOrder.model;

public class FoodCategory {

    private Long categoryId;
    private String name;

    public FoodCategory() {}

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}