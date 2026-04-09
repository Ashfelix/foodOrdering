package com.FoodOrder.dto.response;

public class KitchenResponse {

    private Long kitchenId;
    private String name;
    private Boolean isActive;

    public KitchenResponse() {}

    public Long getKitchenId() { return kitchenId; }
    public void setKitchenId(Long kitchenId) { this.kitchenId = kitchenId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}