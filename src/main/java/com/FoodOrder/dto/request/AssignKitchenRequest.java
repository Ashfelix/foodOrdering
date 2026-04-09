package com.FoodOrder.dto.request;

import jakarta.validation.constraints.NotNull;

public class AssignKitchenRequest {

    @NotNull(message = "Kitchen ID is required")
    private Long kitchenId;

    public AssignKitchenRequest() {}

    public Long getKitchenId() { return kitchenId; }
    public void setKitchenId(Long kitchenId) { this.kitchenId = kitchenId; }
}