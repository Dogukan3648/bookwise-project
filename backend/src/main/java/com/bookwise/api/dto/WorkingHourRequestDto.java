package com.bookwise.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record WorkingHourRequestDto(
        @NotNull
        @Min(1)
        @Max(7)
        Short dayOfWeek,

        @NotNull
        @Min(0)
        @Max(1439)
        Short startMinute,

        @NotNull
        @Min(1)
        @Max(1440)
        Short endMinute
) {
}
