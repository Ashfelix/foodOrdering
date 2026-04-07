package com.FoodOrder.service;

import com.FoodOrder.dto.request.LoginRequest;
import com.FoodOrder.dto.response.LoginResponse;
import com.FoodOrder.entity.User;
import com.FoodOrder.exception.UnauthorizedException;
import com.FoodOrder.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthService authService;

    private User normalUser;
    private User adminUser;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        normalUser = new User();
        normalUser.setUserId(1L);
        normalUser.setName("Vimal");
        normalUser.setEmail("vimal@food.com");
        normalUser.setPassword("pass123");
        normalUser.setIsAdmin(0);

        adminUser = new User();
        adminUser.setUserId(2L);
        adminUser.setName("Admin User");
        adminUser.setEmail("admin@food.com");
        adminUser.setPassword("admin123");
        adminUser.setIsAdmin(1);

        loginRequest = new LoginRequest();
        loginRequest.setEmail("vimal@food.com");
        loginRequest.setPassword("pass123");
    }

    // ── Happy Path ────────────────────────────────────────────────────────────

    @Test
    void login_validNormalUser_returnsLoginResponse() {
        when(userRepository.findByEmailAndPassword("vimal@food.com", "pass123"))
                .thenReturn(Optional.of(normalUser));

        LoginResponse response = authService.login(loginRequest);

        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertEquals("Vimal", response.getName());
        assertEquals("vimal@food.com", response.getEmail());
        assertEquals(0, response.getIsAdmin());
    }

    @Test
    void login_validAdminUser_returnsIsAdminOne() {
        LoginRequest adminRequest = new LoginRequest();
        adminRequest.setEmail("admin@food.com");
        adminRequest.setPassword("admin123");

        when(userRepository.findByEmailAndPassword("admin@food.com", "admin123"))
                .thenReturn(Optional.of(adminUser));

        LoginResponse response = authService.login(adminRequest);

        assertNotNull(response);
        assertEquals(2L, response.getUserId());
        assertEquals("Admin User", response.getName());
        assertEquals(1, response.getIsAdmin());
    }

    @Test
    void login_validCredentials_repositoryCalledExactlyOnce() {
        when(userRepository.findByEmailAndPassword("vimal@food.com", "pass123"))
                .thenReturn(Optional.of(normalUser));

        authService.login(loginRequest);

        verify(userRepository, times(1))
                .findByEmailAndPassword("vimal@food.com", "pass123");
    }

    @Test
    void login_validUser_allResponseFieldsMapped() {
        when(userRepository.findByEmailAndPassword("vimal@food.com", "pass123"))
                .thenReturn(Optional.of(normalUser));

        LoginResponse response = authService.login(loginRequest);

        // Ensure no field is null or default
        assertNotNull(response.getUserId());
        assertNotNull(response.getName());
        assertNotNull(response.getEmail());
        assertNotNull(response.getIsAdmin());
    }

    // ── Failure Path ──────────────────────────────────────────────────────────

    @Test
    void login_wrongPassword_throwsUnauthorizedException() {
        when(userRepository.findByEmailAndPassword("vimal@food.com", "wrongpass"))
                .thenReturn(Optional.empty());

        loginRequest.setPassword("wrongpass");

        UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                () -> authService.login(loginRequest));

        assertEquals("Invalid email or password", ex.getMessage());
    }

    @Test
    void login_wrongEmail_throwsUnauthorizedException() {
        when(userRepository.findByEmailAndPassword("nobody@food.com", "pass123"))
                .thenReturn(Optional.empty());

        loginRequest.setEmail("nobody@food.com");

        assertThrows(UnauthorizedException.class, () -> authService.login(loginRequest));
    }

    @Test
    void login_bothFieldsWrong_throwsUnauthorizedException() {
        when(userRepository.findByEmailAndPassword("x@x.com", "xxxxx"))
                .thenReturn(Optional.empty());

        loginRequest.setEmail("x@x.com");
        loginRequest.setPassword("xxxxx");

        assertThrows(UnauthorizedException.class, () -> authService.login(loginRequest));
    }

    @Test
    void login_failure_repositoryStillCalledOnce() {
        when(userRepository.findByEmailAndPassword("bad@food.com", "bad"))
                .thenReturn(Optional.empty());

        loginRequest.setEmail("bad@food.com");
        loginRequest.setPassword("bad");

        assertThrows(UnauthorizedException.class, () -> authService.login(loginRequest));

        verify(userRepository, times(1)).findByEmailAndPassword("bad@food.com", "bad");
    }
}