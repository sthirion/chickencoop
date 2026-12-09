package com.thirion.chickencoop.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "invites")
public class Invite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private boolean used = false;

    @Column(name = "coop_id")
    private Long coopId;

    @Column(name = "granted_role")
    @Enumerated(EnumType.STRING)
    private UserRole grantedRole = UserRole.USER;

    public Invite() {}

    public Invite(String token, Instant expiresAt) {
        this.token = token;
        this.expiresAt = expiresAt;
    }

    public Long getId() { return id; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }

    public boolean isUsed() { return used; }
    public void setUsed(boolean used) { this.used = used; }

    public Long getCoopId() { return coopId; }
    public void setCoopId(Long coopId) { this.coopId = coopId; }

    public UserRole getGrantedRole() { return grantedRole; }
    public void setGrantedRole(UserRole grantedRole) { this.grantedRole = grantedRole; }
}
