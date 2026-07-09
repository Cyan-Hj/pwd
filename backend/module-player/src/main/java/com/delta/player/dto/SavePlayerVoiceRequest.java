package com.delta.player.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SavePlayerVoiceRequest(
        @NotBlank String title,
        @NotBlank String type,
        @NotBlank String url,
        @NotNull @Min(1) @Max(60) Integer duration,
        @NotNull Integer sortOrder
) {
}
