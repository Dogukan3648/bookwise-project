package com.bookwise.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.OffsetDateTime;

public record AppointmentRequestDto(
        @NotNull
        @Positive
        Long employeeId,

        @NotNull
        @Positive
        Long serviceId,

        @NotNull
        OffsetDateTime startAt
) {
}
