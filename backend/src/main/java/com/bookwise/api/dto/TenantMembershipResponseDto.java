package com.bookwise.api.dto;

import com.bookwise.api.enums.TenantRole;

import java.time.OffsetDateTime;

public record TenantMembershipResponseDto(Long id, Long tenantId, Long userId, TenantRole role,boolean active,
    OffsetDateTime createdAt,OffsetDateTime updatedAt) {
}
