package com.thirion.chickencoop.security;

import com.thirion.chickencoop.entity.User;
import com.thirion.chickencoop.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @MockBean
    private UserService userService;

    private String validToken;
    private User testUser;

    @BeforeEach
    void setup() {
        testUser = new User();
        testUser.setEmail("test@example.com");
        testUser.setPassword("encodedPassword");
        testUser.setFullName("Test User");

        validToken = jwtUtil.generateToken("test@example.com", "USER", null);

        when(userService.findByEmail(anyString())).thenReturn(Optional.of(testUser));
    }

    @Test
    void testAccessProtectedEndpointWithValidToken() throws Exception {
        mockMvc.perform(get("/api/chickens")
                .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk());
    }

    @Test
    void testAccessProtectedEndpointWithoutToken() throws Exception {
        mockMvc.perform(get("/api/chickens"))
                .andExpect(status().isForbidden());
    }

    @Test
    void testAccessProtectedEndpointWithInvalidToken() throws Exception {
        mockMvc.perform(get("/api/chickens")
                .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isForbidden());
    }

    @Test
    void testAccessProtectedEndpointWithMalformedHeader() throws Exception {
        mockMvc.perform(get("/api/chickens")
                .header("Authorization", "InvalidFormat " + validToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void testAccessPublicEndpointWithoutToken() throws Exception {
        mockMvc.perform(get("/api/egg-records/performance"))
                .andExpect(status().isOk());
    }

    @Test
    void testAccessAuthEndpointWithoutToken() throws Exception {
        mockMvc.perform(get("/api/auth/register"))
                .andExpect(status().isMethodNotAllowed()); // GET not allowed, only POST
    }

    @Test
    @WithMockUser
    void testAccessProtectedEndpointWithMockUser() throws Exception {
        mockMvc.perform(get("/api/chickens"))
                .andExpect(status().isOk());
    }

    @Test
    void testTokenExtraction() throws Exception {
        String email = jwtUtil.getEmailFromToken(validToken);
        assert email.equals("test@example.com");
    }

    @Test
    void testTokenValidation() throws Exception {
        boolean isValid = jwtUtil.validateToken(validToken);
        assert isValid;
    }
}
