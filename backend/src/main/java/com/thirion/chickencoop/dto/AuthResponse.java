package com.thirion.chickencoop.dto;

public class AuthResponse {
    private String token;
    private String email;
    private String fullName;
    private String role;
    private Long coopId;
    private String coopName;

    public AuthResponse() {}

    public AuthResponse(String token, String email, String fullName, String role, Long coopId, String coopName) {
        this.token = token;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
        this.coopId = coopId;
        this.coopName = coopName;
    }

    // Getters and Setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Long getCoopId() { return coopId; }
    public void setCoopId(Long coopId) { this.coopId = coopId; }

    public String getCoopName() { return coopName; }
    public void setCoopName(String coopName) { this.coopName = coopName; }
}
