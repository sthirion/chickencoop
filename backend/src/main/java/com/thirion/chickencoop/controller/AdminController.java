package com.thirion.chickencoop.controller;

import com.thirion.chickencoop.entity.Coop;
import com.thirion.chickencoop.entity.Invite;
import com.thirion.chickencoop.entity.UserRole;
import com.thirion.chickencoop.repository.CoopRepository;
import com.thirion.chickencoop.service.InviteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = { "http://localhost:5173", "${FRONTEND_URL:http://localhost:5173}" })
public class AdminController {

    record InviteRequest(Long coopId, String role) {}
    record CoopRequest(String name) {}

    @Autowired
    private InviteService inviteService;

    @Autowired
    private CoopRepository coopRepository;

    @PostMapping("/invites")
    public ResponseEntity<?> createInvite(@RequestBody InviteRequest body) {
        UserRole grantedRole = UserRole.USER;
        if (body.role() != null) {
            try { grantedRole = UserRole.valueOf(body.role()); } catch (IllegalArgumentException ignored) {}
        }
        Invite invite = inviteService.createInvite(body.coopId(), grantedRole);
        return ResponseEntity.ok(Map.of(
                "token", invite.getToken(),
                "expiresAt", invite.getExpiresAt().toString()));
    }

    @PostMapping("/coops")
    public ResponseEntity<?> createCoop(@RequestBody CoopRequest body) {
        Coop coop = coopRepository.save(new Coop(body.name()));
        return ResponseEntity.ok(Map.of("id", coop.getId(), "name", coop.getName()));
    }

    @GetMapping("/coops")
    public ResponseEntity<List<Coop>> listCoops() {
        return ResponseEntity.ok(coopRepository.findAll());
    }
}
