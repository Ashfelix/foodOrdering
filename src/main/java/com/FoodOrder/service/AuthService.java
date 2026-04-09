package com.FoodOrder.service;

import com.FoodOrder.dto.request.LoginRequest;
import com.FoodOrder.dto.response.LoginResponse;
//import com.FoodOrder.entity.User;
import com.FoodOrder.model.User;
import com.FoodOrder.exception.UnauthorizedException;
import com.FoodOrder.repository.UserRepository;
import com.FoodOrder.mapper.UserMapper;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserMapper userMapper;

    public AuthService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userMapper
                .findByEmailAndPassword(request.getEmail(), request.getPassword())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        LoginResponse response = new LoginResponse();
        response.setUserId(user.getUserId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setIsAdmin(user.getIsAdmin());
        return response;
    }
}