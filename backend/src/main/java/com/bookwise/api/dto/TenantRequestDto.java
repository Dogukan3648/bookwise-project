package com.bookwise.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TenantRequestDto(
        @NotBlank
        @Size(max = 150)
        String name,

        @NotBlank
        @Size(max = 160)
        String slug,

        String description,

        @Size(max = 500)
        String address,

        @NotBlank
        @Size(max = 100)
        String timeZone
) {
}
