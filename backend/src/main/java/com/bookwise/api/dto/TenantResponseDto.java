package com.bookwise.api.dto;

import java.time.OffsetDateTime;

public record TenantResponseDto(Long id, String name, String slug, String description, String address,
                                String timeZone, boolean active, OffsetDateTime createdAt,OffsetDateTime updatedAt) {
}
