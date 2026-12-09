package com.thirion.chickencoop.controller;

import com.thirion.chickencoop.entity.Coop;
import com.thirion.chickencoop.entity.Invite;
import com.thirion.chickencoop.entity.UserRole;
import com.thirion.chickencoop.repository.CoopRepository;
import com.thirion.chickencoop.service.InviteService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/coop")
@CrossOrigin(origins = { "http://localhost:5173", "${FRONTEND_URL:http://localhost:5173}" })
public class CoopController {

    @Autowired
    private InviteService inviteService;

    @Autowired
    private CoopRepository coopRepository;

    @PostMapping("/invites")
    public ResponseEntity<?> createInvite(HttpServletRequest request) {
        Long coopId = (Long) request.getAttribute("coopId");
        if (coopId == null) {
            // ADMIN has no coopId — use the first (default) coop
            List<Coop> coops = coopRepository.findAll();
            if (coops.isEmpty()) {
                return ResponseEntity.badRequest().body("No coops exist yet");
            }
            coopId = coops.get(0).getId();
        }
        Invite invite = inviteService.createInvite(coopId, UserRole.USER);
        return ResponseEntity.ok(Map.of(
                "token", invite.getToken(),
                "expiresAt", invite.getExpiresAt().toString()));
    }
}
