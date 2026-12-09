package com.bookwise.api.service;

import com.bookwise.api.entity.TenantMembership;
import com.bookwise.api.enums.TenantRole;

import java.util.List;

public interface TenantMembershipService {
    TenantMembership findById(Long tenantId,Long userId,Long membershipId);

    List<TenantMembership> findAll(Long tenantId,Long userId);

    List<TenantMembership> findAllByUserId(Long userId);

    TenantMembership update(Long tenantId, Long userId, Long membershipId, TenantRole role);

    void delete(Long tenantId,Long userId,Long membershipId);
}
