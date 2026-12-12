package com.bookwise.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmployeeRequestDto(
        @NotBlank
        @Size(max = 120)
        String displayName,

        String bio


        ) {
}
