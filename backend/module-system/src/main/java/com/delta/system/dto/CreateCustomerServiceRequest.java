package com.delta.system.dto;

import com.delta.system.enums.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateCustomerServiceRequest(
        @NotBlank String phone,
        @NotBlank String nickname,
        @NotNull UserRole role
) {
}
