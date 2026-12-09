package com.thirion.chickencoop.controller;

import com.thirion.chickencoop.dto.AuthResponse;
import com.thirion.chickencoop.dto.LoginRequest;
import com.thirion.chickencoop.dto.RegisterRequest;
import com.thirion.chickencoop.entity.User;
import com.thirion.chickencoop.repository.CoopRepository;
import com.thirion.chickencoop.security.JwtUtil;
import com.thirion.chickencoop.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = { "http://localhost:5173", "${FRONTEND_URL:http://localhost:5173}" })
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CoopRepository coopRepository;

    private String resolveCoopName(Long coopId) {
        if (coopId == null) return null;
        return coopRepository.findById(coopId).map(c -> c.getName()).orElse(null);
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            User user = userService.registerUser(
                    request.getEmail(),
                    request.getPassword(),
                    request.getFullName(),
                    request.getInviteToken());

            String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), user.getCoopId());
            AuthResponse response = new AuthResponse(token, user.getEmail(), user.getFullName(),
                    user.getRole().name(), user.getCoopId(), resolveCoopName(user.getCoopId()));

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Optional<User> userOptional = userService.findByEmail(request.getEmail());

        if (userOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }

        User user = userOptional.get();

        if (!userService.validatePassword(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), user.getCoopId());
        AuthResponse response = new AuthResponse(token, user.getEmail(), user.getFullName(),
                user.getRole().name(), user.getCoopId(), resolveCoopName(user.getCoopId()));

        return ResponseEntity.ok(response);
    }
}
