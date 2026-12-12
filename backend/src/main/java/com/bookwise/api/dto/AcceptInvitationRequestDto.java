package com.bookwise.api.dto;

import jakarta.validation.constraints.NotBlank;

public record AcceptInvitationRequestDto(@NotBlank String token) {
}
