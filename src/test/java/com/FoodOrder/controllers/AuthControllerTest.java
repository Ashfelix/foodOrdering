package com.FoodOrder.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.FoodOrder.dto.request.LoginRequest;
import com.FoodOrder.dto.response.LoginResponse;
import com.FoodOrder.exception.GlobalExceptionHandler;
import com.FoodOrder.exception.UnauthorizedException;
import com.FoodOrder.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private AuthService authService; // This service would now call MyBatis Mappers internally

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void login_validNormalUser_returns200() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("vimal@food.com");
        request.setPassword("pass123");

        // MyBatis often maps TINYINT/INT to Integer. 
        // We ensure the Mock response matches your MyBatis DTO expectations.
        LoginResponse response = new LoginResponse();
        response.setUserId(1L);
        response.setName("Vimal");
        response.setEmail("vimal@food.com");
        response.setIsAdmin(0); 

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.name").value("Vimal"))
                .andExpect(jsonPath("$.email").value("vimal@food.com"))
                .andExpect(jsonPath("$.isAdmin").value(0));
    }

    @Test
    void login_validAdminUser_returnsIsAdminOne() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("admin@food.com");
        request.setPassword("admin123");

        LoginResponse response = new LoginResponse();
        response.setUserId(2L);
        response.setName("Admin User");
        response.setEmail("admin@food.com");
        response.setIsAdmin(1); // Standard MyBatis mapping for admin flags

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isAdmin").value(1));
    }

    @Test
    void login_invalidCredentials_returns401() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("wrong@food.com");
        request.setPassword("wrongpass");

        // In MyBatis, if a query returns null, your service likely 
        // checks it and throws this custom exception.
        when(authService.login(any()))
                .thenThrow(new UnauthorizedException("Invalid email or password"));

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void login_validationFails_serviceNeverCalled() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("bad-email");
        request.setPassword("pass");

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        // Verification remains the same: ensure logic doesn't reach the MyBatis-backed service
        verify(authService, never()).login(any());
    }

    @Test
    void login_emptyRequestBody_returns400() throws Exception {
        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}