package com.FoodOrder.dto.request;

import jakarta.validation.constraints.NotBlank;

public class KitchenRequest {

    @NotBlank(message = "Kitchen name is required")
    private String name;

    private Boolean isActive = true;

    public KitchenRequest() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}