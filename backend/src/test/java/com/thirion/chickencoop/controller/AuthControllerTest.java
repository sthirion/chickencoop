package com.thirion.chickencoop.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thirion.chickencoop.dto.AuthResponse;
import com.thirion.chickencoop.entity.User;
import com.thirion.chickencoop.security.JwtUtil;
import com.thirion.chickencoop.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtUtil jwtUtil;

    @Test
    void testRegisterSuccess() throws Exception {
        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword");
        user.setFullName("Test User");

        when(userService.registerUser(anyString(), anyString(), anyString(), anyString())).thenReturn(user);
when(jwtUtil.generateToken(anyString(), anyString(), nullable(Long.class))).thenReturn("mock-jwt-token");

        String requestBody = "{\"email\":\"test@example.com\",\"password\":\"password123\",\"fullName\":\"Test User\",\"inviteToken\":\"test-token\"}";

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("mock-jwt-token"))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    void testRegisterDuplicateEmail() throws Exception {
        when(userService.registerUser(anyString(), anyString(), anyString(), anyString()))
                .thenThrow(new IllegalArgumentException("Email already exists"));

        String requestBody = "{\"email\":\"existing@example.com\",\"password\":\"password123\",\"fullName\":\"Test User\",\"inviteToken\":\"test-token\"}";

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Email already exists"));
    }

    @Test
    void testLoginSuccess() throws Exception {
        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword");
        user.setFullName("Test User");

        when(userService.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(userService.validatePassword(anyString(), anyString())).thenReturn(true);
        when(jwtUtil.generateToken(anyString(), anyString(), nullable(Long.class))).thenReturn("mock-jwt-token");

        String requestBody = "{\"email\":\"test@example.com\",\"password\":\"password123\"}";

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mock-jwt-token"))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    void testLoginUserNotFound() throws Exception {
        when(userService.findByEmail(anyString())).thenReturn(Optional.empty());

        String requestBody = "{\"email\":\"nonexistent@example.com\",\"password\":\"password123\"}";

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Invalid credentials"));
    }

    @Test
    void testLoginInvalidPassword() throws Exception {
        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword");

        when(userService.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(userService.validatePassword(anyString(), anyString())).thenReturn(false);

        String requestBody = "{\"email\":\"test@example.com\",\"password\":\"wrongpassword\"}";

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Invalid credentials"));
    }

    @Test
    void testRegisterWithMissingFields() throws Exception {
        // When password or fullName is null, the service will be called with null
        // values
        // This could cause unexpected behavior, so we test that it fails appropriately
        when(userService.registerUser(anyString(), isNull(), isNull(), any()))
                .thenThrow(new IllegalArgumentException("Required fields are missing"));

        String requestBody = "{\"email\":\"test@example.com\"}";

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testLoginWithMissingFields() throws Exception {
        when(userService.findByEmail(anyString())).thenReturn(Optional.empty());

        String requestBody = "{\"email\":\"test@example.com\"}";

        // Missing password results in null, which causes 401 "Invalid credentials"
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isUnauthorized());
    }
}
