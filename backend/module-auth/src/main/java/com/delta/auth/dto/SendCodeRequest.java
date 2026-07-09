package com.delta.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record SendCodeRequest(
        @NotBlank String phone
) {
}
