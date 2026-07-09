package com.delta.player.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SaveReviewRequest(
        @NotNull Long serviceRecordId,
        @NotNull Long playerId,
        @NotNull @Min(1) @Max(5) Integer rating,
        String content,
        @NotBlank String tags
) {
}
