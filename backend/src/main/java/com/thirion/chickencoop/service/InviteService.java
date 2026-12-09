package com.thirion.chickencoop.service;

import com.thirion.chickencoop.entity.Invite;
import com.thirion.chickencoop.entity.UserRole;
import com.thirion.chickencoop.repository.InviteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class InviteService {

    @Autowired
    private InviteRepository inviteRepository;

    public Invite createInvite(Long coopId, UserRole grantedRole) {
        String token = UUID.randomUUID().toString();
        Instant expiresAt = Instant.now().plus(7, ChronoUnit.DAYS);
        Invite invite = new Invite(token, expiresAt);
        invite.setCoopId(coopId);
        invite.setGrantedRole(grantedRole != null ? grantedRole : UserRole.USER);
        return inviteRepository.save(invite);
    }

    @Transactional
    public Invite validateAndConsume(String token) {
        Invite invite = inviteRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid invite token"));
        if (invite.isUsed()) {
            throw new IllegalArgumentException("Invite token already used");
        }
        if (Instant.now().isAfter(invite.getExpiresAt())) {
            throw new IllegalArgumentException("Invite token expired");
        }
        invite.setUsed(true);
        return inviteRepository.save(invite);
    }
}
