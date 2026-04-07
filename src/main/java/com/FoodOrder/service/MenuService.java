package com.FoodOrder.service;

import com.FoodOrder.dto.response.MenuItemResponse;
import com.FoodOrder.entity.FoodItem;
import com.FoodOrder.repository.FoodItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class MenuService {

    private final FoodItemRepository foodItemRepository;

    public MenuService(FoodItemRepository foodItemRepository) {
        this.foodItemRepository = foodItemRepository;
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> getAllMenuItems() {
        List<FoodItem> items = foodItemRepository.findAllWithCategory();
        List<MenuItemResponse> result = new ArrayList<>();

        for (FoodItem item : items) {
            MenuItemResponse dto = new MenuItemResponse();
            dto.setItemId(item.getItemId());
            dto.setCategoryId(item.getCategory().getCategoryId());
            dto.setCategoryName(item.getCategory().getName());
            dto.setName(item.getName());
            dto.setDescription(item.getDescription());
            dto.setPrice(item.getPrice());
            result.add(dto);
        }

        return result;
    }
}