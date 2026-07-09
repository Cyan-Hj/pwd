package com.delta.system.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record UpdatePlayerDepositRequest(
        @NotNull @DecimalMin("0.00") BigDecimal deposit
) {}
