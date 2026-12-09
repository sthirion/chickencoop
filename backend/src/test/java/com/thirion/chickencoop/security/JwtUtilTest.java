package com.thirion.chickencoop.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret",
                "testSecretKeyForJWTTokenGenerationThatIsAtLeast256BitsLongForHS256Algorithm");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 86400000L); // 24 hours
    }

    @Test
    void testGenerateToken() {
        String email = "test@example.com";
        String token = jwtUtil.generateToken(email, "USER", null);
        assertFalse(token.isEmpty());
    }

    @Test
    void testGetEmailFromToken() {
        String email = "test@example.com";
        String token = jwtUtil.generateToken(email, "USER", null);

        String extractedEmail = jwtUtil.getEmailFromToken(token);

        assertEquals(email, extractedEmail);
    }

    @Test
    void testValidateToken() {
        String email = "test@example.com";
        String token = jwtUtil.generateToken(email, "USER", null);

        boolean isValid = jwtUtil.validateToken(token);

        assertTrue(isValid);
    }

    @Test
    void testValidateInvalidToken() {
        String invalidToken = "invalid.token.here";

        boolean isValid = jwtUtil.validateToken(invalidToken);

        assertFalse(isValid);
    }

    @Test
    void testGetCoopIdFromToken() {
        String token = jwtUtil.generateToken("user@example.com", "USER", 42L);

        Long coopId = jwtUtil.getCoopIdFromToken(token);

        assertEquals(42L, coopId);
    }

    @Test
    void testGetCoopIdFromTokenNullForAdmin() {
        String token = jwtUtil.generateToken("admin@example.com", "ADMIN", null);

        Long coopId = jwtUtil.getCoopIdFromToken(token);

        assertNull(coopId);
    }

    @Test
    void testValidateExpiredToken() {
        // Create a token with very short expiration
        JwtUtil shortExpirationJwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(shortExpirationJwtUtil, "secret",
                "testSecretKeyForJWTTokenGenerationThatIsAtLeast256BitsLongForHS256Algorithm");
        ReflectionTestUtils.setField(shortExpirationJwtUtil, "expiration", -1L); // Already expired

        String email = "test@example.com";
        String token = shortExpirationJwtUtil.generateToken(email, "USER", null);

        // Token should be invalid because it's expired
        assertFalse(shortExpirationJwtUtil.validateToken(token));
    }
}
