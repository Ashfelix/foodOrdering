package com.FoodOrder.mapper;

import com.FoodOrder.model.FoodItem;

import java.util.List;
import java.util.Optional;

public interface FoodItemMapper {

    List<FoodItem> findAllWithCategory();

    Optional<FoodItem> findById(Long itemId);
}