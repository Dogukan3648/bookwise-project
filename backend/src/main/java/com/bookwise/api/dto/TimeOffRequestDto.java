package com.bookwise.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public record TimeOffRequestDto(
        @NotNull
        OffsetDateTime startAt,

        @NotNull
        OffsetDateTime endAt,

        @Size(max = 255)
        String reason
) {
}
