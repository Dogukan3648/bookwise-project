package com.bookwise.api.controller;

import com.bookwise.api.dto.AcceptInvitationRequestDto;
import com.bookwise.api.dto.TenantInvitationRequestDto;
import com.bookwise.api.dto.TenantInvitationResponseDto;
import com.bookwise.api.dto.TenantMembershipResponseDto;
import com.bookwise.api.entity.TenantMembership;
import com.bookwise.api.service.TenantInvitationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/invitations")
public class TenantInvitationController {
    private TenantInvitationService tenantInvitationService;

    @Autowired
    public TenantInvitationController(TenantInvitationService tenantInvitationService){
        this.tenantInvitationService = tenantInvitationService;
    }

    @PostMapping("/{tenantId}")
    public TenantInvitationResponseDto save(@PathVariable Long tenantId, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody TenantInvitationRequestDto dto){
        Long userId = Long.valueOf(jwt.getSubject());

        return tenantInvitationService.save(tenantId,userId,dto.invitedUserId());
    }
    @PostMapping("/accept")
    public TenantMembershipResponseDto acceptInvitation(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AcceptInvitationRequestDto dto){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(tenantInvitationService.acceptInvitation(dto.token(),userId));
    }

    @DeleteMapping("/{tenantId}/{invitationId}")
    public void delete(@PathVariable Long tenantId,@PathVariable Long invitationId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        tenantInvitationService.delete(tenantId,userId,invitationId);
    }

    private TenantMembershipResponseDto toDto(TenantMembership membership){
        return new TenantMembershipResponseDto(
                membership.getId(),
                membership.getTenant().getId(),
                membership.getUser().getId(),
                membership.getRole(),
                membership.isActive(),
                membership.getCreatedAt(),
                membership.getUpdatedAt()
        );
    }
}
