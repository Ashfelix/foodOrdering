package com.FoodOrder.dto.response;

public class CategoryResponse {

    private Long categoryId;
    private String name;

    public CategoryResponse() {}

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}