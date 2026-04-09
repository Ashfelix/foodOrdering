package com.FoodOrder.mapper;

import com.FoodOrder.model.User;

import java.util.Optional;

public interface UserMapper {

    Optional<User> findByEmailAndPassword(String email, String password);

    Optional<User> findById(Long userId);

    boolean existsById(Long userId);
}