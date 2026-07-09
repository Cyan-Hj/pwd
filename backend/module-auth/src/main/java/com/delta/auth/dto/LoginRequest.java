package com.delta.auth.dto;

import com.delta.system.enums.UserRole;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank String phone,
        String code,
        String password,
        UserRole role
) {
}
