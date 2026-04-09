package com.FoodOrder.service;

import com.FoodOrder.dto.response.MenuItemResponse;
//import com.FoodOrder.entity.FoodItem;
import com.FoodOrder.model.FoodItem;
import com.FoodOrder.mapper.FoodItemMapper;
//import com.FoodOrder.repository.FoodItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class MenuService {

    private final FoodItemMapper foodItemMapper;

    public MenuService(FoodItemMapper foodItemMapper) {
        this.foodItemMapper = foodItemMapper;
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> getAllMenuItems() {
        List<FoodItem> items = foodItemMapper.findAllWithCategory();
        List<MenuItemResponse> result = new ArrayList<>();

        for (FoodItem item : items) {
            MenuItemResponse dto = new MenuItemResponse();
            dto.setItemId(item.getItemId());
            dto.setCategoryId(item.getCategoryId());
            dto.setCategoryName(item.getCategoryName());
            dto.setName(item.getName());
            dto.setDescription(item.getDescription());
            dto.setPrice(item.getPrice());
            result.add(dto);
        }

        return result;
    }
}