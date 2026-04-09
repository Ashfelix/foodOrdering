package com.FoodOrder.model;

public class Kitchen {

    private Long kitchenId;
    private String name;
    private Boolean isActive;

    public Kitchen() {}

    public Long getKitchenId() { return kitchenId; }
    public void setKitchenId(Long kitchenId) { this.kitchenId = kitchenId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}