package com.bookwise.api.dto;

import java.time.OffsetDateTime;

public record UserResponseDto(Long id, String fullName, String email, boolean active,
                              OffsetDateTime createdAt,OffsetDateTime updatedAt) {
}
