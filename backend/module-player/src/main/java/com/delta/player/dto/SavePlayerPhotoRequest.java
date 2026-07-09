package com.delta.player.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SavePlayerPhotoRequest(
        @NotBlank String url,
        @NotBlank String category,
        @NotNull Integer sortOrder
) {
}
