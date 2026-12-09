package com.thirion.chickencoop.controller;

import com.thirion.chickencoop.entity.Invite;
import com.thirion.chickencoop.entity.UserRole;
import com.thirion.chickencoop.service.InviteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CoopControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InviteService inviteService;

    @Test
    @WithMockUser(roles = "COOP_ADMIN")
    void testCreateInviteAsCoopAdmin() throws Exception {
        Invite invite = new Invite("test-token", Instant.now().plus(7, ChronoUnit.DAYS));
        // DataSeeder creates the default coop; InviteService is mocked
        when(inviteService.createInvite(anyLong(), any(UserRole.class))).thenReturn(invite);

        mockMvc.perform(post("/api/coop/invites"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("test-token"))
                .andExpect(jsonPath("$.expiresAt").exists());
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCreateInviteAsUserForbidden() throws Exception {
        mockMvc.perform(post("/api/coop/invites"))
                .andExpect(status().isForbidden());
    }

    @Test
    void testCreateInviteUnauthenticated() throws Exception {
        mockMvc.perform(post("/api/coop/invites"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreateInviteAsAdminUsesDefaultCoop() throws Exception {
        Invite invite = new Invite("admin-token", Instant.now().plus(7, ChronoUnit.DAYS));
        when(inviteService.createInvite(anyLong(), any(UserRole.class))).thenReturn(invite);

        mockMvc.perform(post("/api/coop/invites"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("admin-token"));
    }
}
