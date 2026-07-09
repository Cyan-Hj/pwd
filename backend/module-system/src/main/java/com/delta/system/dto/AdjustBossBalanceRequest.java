package com.delta.system.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record AdjustBossBalanceRequest(
        @NotNull BigDecimal delta
) {}
