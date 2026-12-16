package com.bookwise.api.service;

import com.bookwise.api.dto.TenantInvitationResponseDto;
import com.bookwise.api.entity.Tenant;
import com.bookwise.api.entity.TenantInvitation;
import com.bookwise.api.entity.TenantMembership;
import com.bookwise.api.entity.User;
import com.bookwise.api.enums.TenantRole;
import com.bookwise.api.exception.BookwiseException;
import com.bookwise.api.repository.TenantInvitationRepository;
import com.bookwise.api.repository.TenantMembershipRepository;
import com.bookwise.api.repository.TenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class TenantInvitationServiceImpl implements TenantInvitationService {

    private TenantInvitationRepository tenantInvitationRepository;
    private TenantMembershipRepository tenantMembershipRepository;
    private TenantRepository tenantRepository;
    private UserService userService;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Autowired
    public TenantInvitationServiceImpl(
            TenantInvitationRepository tenantInvitationRepository,
            TenantMembershipRepository tenantMembershipRepository,
            TenantRepository tenantRepository,
            UserService userService) {

        this.tenantInvitationRepository = tenantInvitationRepository;
        this.tenantMembershipRepository = tenantMembershipRepository;
        this.tenantRepository = tenantRepository;
        this.userService = userService;
    }

    @Override
    @Transactional
    public TenantInvitationResponseDto save(Long tenantId, Long userId, Long invitedUserId) {

        Tenant tenant = getActiveTenantForUpdate(tenantId);
        TenantMembership adminMembership = getAdminMembership(tenantId, userId);

        User invitedUser = userService.findById(invitedUserId);

        if (userId.equals(invitedUserId)) {
            throw new BookwiseException(
                    "You cannot invite yourself", HttpStatus.BAD_REQUEST);
        }

        if (tenantMembershipRepository
                .findByTenantIdAndUserIdAndActiveTrue(tenantId, invitedUserId)
                .isPresent()) {
            throw new BookwiseException(
                    "User is already a member", HttpStatus.CONFLICT);
        }

        String token = generateToken();
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        TenantInvitation invitation = new TenantInvitation();

        invitation.setTenant(tenant);
        invitation.setInvitedUser(invitedUser);
        invitation.setInvitedByMembership(adminMembership);
        invitation.setTokenHash(hashToken(token));
        invitation.setCreatedAt(now);
        invitation.setExpiresAt(now.plusHours(48));

       TenantInvitation savedInvitation = tenantInvitationRepository.save(invitation);

       return new TenantInvitationResponseDto(savedInvitation.getId(),token);
    }

    @Override
    @Transactional
    public TenantMembership acceptInvitation(String token, Long userId) {

        User user = userService.findById(userId);

        if (token == null || token.isBlank()) {
            throw new BookwiseException(
                    "Invalid token", HttpStatus.BAD_REQUEST);
        }

        String tokenHash = hashToken(token);

        Long tenantId = tenantInvitationRepository
                .findTenantIdByTokenHash(tokenHash)
                .orElseThrow(() -> new BookwiseException(
                        "Invitation not found", HttpStatus.NOT_FOUND));

        Tenant tenant = getActiveTenantForUpdate(tenantId);

        TenantInvitation invitation = tenantInvitationRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() -> new BookwiseException(
                        "Invitation not found", HttpStatus.NOT_FOUND));

        invitation = tenantInvitationRepository
                .findByIdForUpdate(tenantId, invitation.getId())
                .orElseThrow(() -> new BookwiseException(
                        "Invitation not found", HttpStatus.NOT_FOUND));

        if (!invitation.getInvitedUser().getId().equals(userId)) {
            throw new BookwiseException(
                    "Access denied", HttpStatus.FORBIDDEN);
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        if (invitation.getAcceptedAt() != null
                || invitation.getRevokedAt() != null
                || !invitation.getExpiresAt().isAfter(now)) {
            throw new BookwiseException(
                    "Invitation is no longer valid", HttpStatus.CONFLICT);
        }

        TenantMembership issuer = invitation.getInvitedByMembership();

        if (!issuer.getTenant().getId().equals(tenantId)
                || !issuer.isActive()
                || issuer.getRole() != TenantRole.ADMIN
                || !issuer.getUser().isActive()) {
            throw new BookwiseException(
                    "Invitation issuer is no longer authorized",
                    HttpStatus.FORBIDDEN);
        }

        TenantMembership membership = tenantMembershipRepository
                .findByTenantIdAndUserId(tenantId, userId)
                .orElse(null);

        if (membership == null) {
            membership = new TenantMembership();
            membership.setTenant(tenant);
            membership.setUser(user);
            membership.setRole(TenantRole.EMPLOYEE);
            membership.setCreatedAt(now);
        } else if (!membership.isActive()) {
            membership.setRole(TenantRole.EMPLOYEE);

        }

        membership.setActive(true);
        membership.setUpdatedAt(now);

        TenantMembership savedMembership =
                tenantMembershipRepository.save(membership);

        invitation.setAcceptedAt(now);
        tenantInvitationRepository.save(invitation);

        return savedMembership;
    }

    @Override
    @Transactional
    public void delete(Long tenantId, Long userId, Long invitationId) {

        getActiveTenantForUpdate(tenantId);
        getAdminMembership(tenantId, userId);

        TenantInvitation invitation = tenantInvitationRepository
                .findByIdForUpdate(tenantId, invitationId)
                .orElseThrow(() -> new BookwiseException(
                        "Invitation not found", HttpStatus.NOT_FOUND));

        if (invitation.getAcceptedAt() != null
                || invitation.getRevokedAt() != null) {
            throw new BookwiseException(
                    "Invitation cannot be revoked", HttpStatus.CONFLICT);
        }

        invitation.setRevokedAt(OffsetDateTime.now(ZoneOffset.UTC));

        tenantInvitationRepository.save(invitation);
    }

    private Tenant getActiveTenantForUpdate(Long tenantId) {

        return tenantRepository.findByIdForUpdate(tenantId)
                .filter(Tenant::isActive)
                .orElseThrow(() -> new BookwiseException(
                        "Tenant not found", HttpStatus.NOT_FOUND));
    }

    private TenantMembership getAdminMembership(Long tenantId, Long userId) {

        userService.findById(userId);

        TenantMembership membership = tenantMembershipRepository
                .findByTenantIdAndUserIdAndActiveTrue(tenantId, userId)
                .orElseThrow(() -> new BookwiseException(
                        "Membership not found", HttpStatus.FORBIDDEN));

        if (membership.getRole() != TenantRole.ADMIN) {
            throw new BookwiseException(
                    "Admin access required", HttpStatus.FORBIDDEN);
        }

        return membership;
    }

    private String generateToken() {

        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private String hashToken(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}