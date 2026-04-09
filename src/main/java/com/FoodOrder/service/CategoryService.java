package com.FoodOrder.service;

import com.FoodOrder.dto.request.CategoryRequest;
import com.FoodOrder.dto.response.CategoryResponse;
import com.FoodOrder.model.FoodCategory;
import com.FoodOrder.exception.ResourceNotFoundException;
import com.FoodOrder.mapper.FoodCategoryMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryService {

    private final FoodCategoryMapper categoryMapper;

    public CategoryService(FoodCategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    public List<CategoryResponse> getAllCategories() {
        List<FoodCategory> categories = categoryMapper.findAll();
        List<CategoryResponse> result = new ArrayList<>();
        for (FoodCategory c : categories) {
            result.add(toResponse(c));
        }
        return result;
    }

    public CategoryResponse getCategoryById(Long id) {
        FoodCategory category = categoryMapper.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        return toResponse(category);
    }

    public CategoryResponse createCategory(CategoryRequest request) {
        FoodCategory category = new FoodCategory();
        category.setName(request.getName());
        categoryMapper.insert(category);
        return toResponse(category);
    }

    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        FoodCategory existing = categoryMapper.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        existing.setName(request.getName());
        int rows = categoryMapper.update(existing);
        if (rows == 0) {
            throw new ResourceNotFoundException("Category not found with id: " + id);
        }
        return toResponse(existing);
    }

    public void deleteCategory(Long id) {
        int rows = categoryMapper.deleteById(id);
        if (rows == 0) {
            throw new ResourceNotFoundException("Category not found with id: " + id);
        }
    }

    private CategoryResponse toResponse(FoodCategory c) {
        CategoryResponse response = new CategoryResponse();
        response.setCategoryId(c.getCategoryId());
        response.setName(c.getName());
        return response;
    }
}