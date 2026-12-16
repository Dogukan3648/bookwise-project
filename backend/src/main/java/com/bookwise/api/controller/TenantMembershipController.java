package com.bookwise.api.controller;

import com.bookwise.api.dto.TenantMembershipRequestDto;
import com.bookwise.api.dto.TenantMembershipResponseDto;

import com.bookwise.api.entity.TenantMembership;
import com.bookwise.api.service.TenantMembershipService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tenants/{tenantId}/memberships")
public class TenantMembershipController {
    private TenantMembershipService tenantMembershipService;

    @Autowired
    public TenantMembershipController(TenantMembershipService tenantMembershipService){
        this.tenantMembershipService = tenantMembershipService;
    }

    @GetMapping
    public List<TenantMembershipResponseDto> findAll(@PathVariable Long tenantId, @AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return tenantMembershipService.findAll(tenantId,userId).stream().map(this::toDto).toList();
    }

    @GetMapping("/{membershipId}")
    public TenantMembershipResponseDto findById(@PathVariable Long tenantId,@PathVariable Long membershipId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(tenantMembershipService.findById(tenantId,userId,membershipId));
    }

    @PutMapping("/{membershipId}")
    public TenantMembershipResponseDto update(@PathVariable Long tenantId, @PathVariable Long membershipId,
                                              @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody TenantMembershipRequestDto dto){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(tenantMembershipService.update(tenantId,userId,membershipId,dto.role()));
    }

    @DeleteMapping("/{membershipId}")
    public void delete(@PathVariable Long tenantId,@PathVariable Long membershipId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        tenantMembershipService.delete(tenantId,userId,membershipId);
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
