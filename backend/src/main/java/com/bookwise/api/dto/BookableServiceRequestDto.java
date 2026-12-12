package com.bookwise.api.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record BookableServiceRequestDto(
        @NotBlank
        @Size(max = 150)
        String name,

        String description,

        @NotNull
        @Min(15)
        @Max(1440)
        Integer durationMinutes,

        @NotNull
        @PositiveOrZero
        @Digits(integer = 10,fraction = 2)
        BigDecimal price
) {
}
