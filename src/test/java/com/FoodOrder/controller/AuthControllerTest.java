package com.FoodOrder.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.FoodOrder.controllers.AuthController;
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
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        // Wire up MockMvc with the global exception handler so error responses work
        mockMvc = MockMvcBuilders
                .standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
    }

    // ── Happy Path ────────────────────────────────────────────────────────────

    @Test
    void login_validNormalUser_returns200() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("vimal@food.com");
        request.setPassword("pass123");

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
        response.setIsAdmin(1);

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isAdmin").value(1));
    }

    @Test
    void login_validRequest_serviceCalledOnce() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("vimal@food.com");
        request.setPassword("pass123");

        LoginResponse response = new LoginResponse();
        response.setUserId(1L);
        response.setName("Vimal");
        response.setEmail("vimal@food.com");
        response.setIsAdmin(0);

        when(authService.login(any())).thenReturn(response);

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(authService, times(1)).login(any(LoginRequest.class));
    }

    @Test
    void login_validRequest_responseContainsNoPassword() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("vimal@food.com");
        request.setPassword("pass123");

        LoginResponse response = new LoginResponse();
        response.setUserId(1L);
        response.setName("Vimal");
        response.setEmail("vimal@food.com");
        response.setIsAdmin(0);

        when(authService.login(any())).thenReturn(response);

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    // ── Failure Path — Service Errors ─────────────────────────────────────────

    @Test
    void login_invalidCredentials_returns401() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("wrong@food.com");
        request.setPassword("wrongpass");

        when(authService.login(any())).thenThrow(new UnauthorizedException("Invalid email or password"));

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    // ── Failure Path — Validation Errors ──────────────────────────────────────

    @Test
    void login_missingEmail_returns400() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setPassword("pass123");
        // email intentionally not set

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_invalidEmailFormat_returns400() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("not-a-valid-email");
        request.setPassword("pass123");

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_missingPassword_returns400() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("vimal@food.com");
        // password intentionally not set

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_emptyRequestBody_returns400() throws Exception {
        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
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

        verify(authService, never()).login(any());
    }
}