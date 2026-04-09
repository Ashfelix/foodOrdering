package com.FoodOrder.mapper;

import com.FoodOrder.model.Kitchen;

import java.util.List;
import java.util.Optional;

public interface KitchenMapper {

    List<Kitchen> findAll();

    Optional<Kitchen> findById(Long kitchenId);

    void insert(Kitchen kitchen);

    int update(Kitchen kitchen);

    int deleteById(Long kitchenId);
}