package com.thirion.chickencoop.service;

import com.thirion.chickencoop.entity.User;
import com.thirion.chickencoop.entity.UserRole;
import com.thirion.chickencoop.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private InviteService inviteService;

    @Value("${admin.email}")
    private String adminEmail;

    public User registerUser(String email, String password, String fullName, String inviteToken) {
        boolean isAdmin = email.equalsIgnoreCase(adminEmail);
        Long coopId = null;
        UserRole role = UserRole.USER;

        if (!isAdmin) {
            if (inviteToken == null || inviteToken.isBlank()) {
                throw new IllegalArgumentException("An invite token is required to register");
            }
            com.thirion.chickencoop.entity.Invite invite = inviteService.validateAndConsume(inviteToken);
            coopId = invite.getCoopId();
            role = invite.getGrantedRole() != null ? invite.getGrantedRole() : UserRole.USER;
        } else {
            role = UserRole.ADMIN;
        }

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setFullName(fullName);
        user.setRole(role);
        user.setCoopId(coopId);

        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public boolean validatePassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}
