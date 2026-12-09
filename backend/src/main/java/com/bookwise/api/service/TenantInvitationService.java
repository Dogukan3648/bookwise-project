package com.bookwise.api.service;

import com.bookwise.api.entity.TenantMembership;

public interface TenantInvitationService {
    String save(Long tenantId,Long userId,Long invitedUserId);

    TenantMembership acceptInvitation(String token,Long userId);

    void delete(Long tenantId,Long userId,Long invitationId);
}
