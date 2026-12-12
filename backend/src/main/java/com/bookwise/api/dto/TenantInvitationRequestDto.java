package com.bookwise.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TenantInvitationRequestDto(@NotNull @Positive Long invitedUserId) {
}
