package com.FoodOrder.mapper;

import com.FoodOrder.model.FoodCategory;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Optional;
@Mapper
public interface FoodCategoryMapper {

    List<FoodCategory> findAll();

    Optional<FoodCategory> findById(Long categoryId);

    void insert(FoodCategory category);

    int update(FoodCategory category);

    int deleteById(Long categoryId);
}