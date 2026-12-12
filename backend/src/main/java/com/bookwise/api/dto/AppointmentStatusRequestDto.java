package com.bookwise.api.dto;

import com.bookwise.api.enums.AppointmentStatus;
import jakarta.validation.constraints.NotNull;

public record AppointmentStatusRequestDto(@NotNull AppointmentStatus status) {
}
