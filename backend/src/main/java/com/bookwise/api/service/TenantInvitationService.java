package com.bookwise.api.service;

import com.bookwise.api.dto.TenantInvitationResponseDto;
import com.bookwise.api.entity.TenantMembership;

public interface TenantInvitationService {
    TenantInvitationResponseDto save(Long tenantId, Long userId, Long invitedUserId);

    TenantMembership acceptInvitation(String token,Long userId);

    void delete(Long tenantId,Long userId,Long invitationId);
}
