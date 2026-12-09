package com.thirion.chickencoop.service;

import com.thirion.chickencoop.entity.Invite;
import com.thirion.chickencoop.entity.User;
import com.thirion.chickencoop.entity.UserRole;
import com.thirion.chickencoop.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private InviteService inviteService;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("test@example.com", "hashedPassword", "Test User");
        testUser.setId(1L);
        ReflectionTestUtils.setField(userService, "adminEmail", "admin@test.com");

        Invite testInvite = new Invite("valid-invite",
                Instant.now().plus(7, ChronoUnit.DAYS));
        testInvite.setGrantedRole(UserRole.USER);
        lenient().when(inviteService.validateAndConsume(anyString())).thenReturn(testInvite);
    }

    @Test
    void testRegisterUserSuccess() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User result = userService.registerUser("test@example.com", "password123", "Test User", "valid-invite");

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
        assertEquals("Test User", result.getFullName());
        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("password123");
    }

    @Test
    void testRegisterUserEmailAlreadyExists() {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.registerUser("test@example.com", "password123", "Test User", "valid-invite");
        });

        assertEquals("Email already exists", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testFindByEmailSuccess() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));

        Optional<User> result = userService.findByEmail("test@example.com");

        assertTrue(result.isPresent());
        assertEquals("test@example.com", result.get().getEmail());
    }

    @Test
    void testFindByEmailNotFound() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        Optional<User> result = userService.findByEmail("notfound@example.com");

        assertFalse(result.isPresent());
    }

    @Test
    void testValidatePasswordSuccess() {
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        boolean result = userService.validatePassword("password123", "hashedPassword");

        assertTrue(result);
        verify(passwordEncoder).matches("password123", "hashedPassword");
    }

    @Test
    void testValidatePasswordFailure() {
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        boolean result = userService.validatePassword("wrongpassword", "hashedPassword");

        assertFalse(result);
    }

    @Test
    void testRegisterCoopAdminWithInvite() {
        Invite coopAdminInvite = new Invite("coop-admin-invite",
                Instant.now().plus(7, ChronoUnit.DAYS));
        coopAdminInvite.setGrantedRole(UserRole.COOP_ADMIN);
        coopAdminInvite.setCoopId(1L);
        when(inviteService.validateAndConsume("coop-admin-invite")).thenReturn(coopAdminInvite);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        userService.registerUser("ca@coop.com", "pass123", "Coop Admin", "coop-admin-invite");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(UserRole.COOP_ADMIN, captor.getValue().getRole());
        assertEquals(1L, captor.getValue().getCoopId());
    }

    @Test
    void testRegisterAdminBypassesInvite() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        userService.registerUser("admin@test.com", "pass123", "Admin", null);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(UserRole.ADMIN, captor.getValue().getRole());
        assertNull(captor.getValue().getCoopId());
        verify(inviteService, never()).validateAndConsume(anyString());
    }
}
