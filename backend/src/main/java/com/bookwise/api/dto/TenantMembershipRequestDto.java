package com.bookwise.api.dto;

import com.bookwise.api.enums.TenantRole;
import jakarta.validation.constraints.NotNull;

public record TenantMembershipRequestDto(@NotNull TenantRole role) {
}
