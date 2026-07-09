package com.delta.system.dto;

import java.math.BigDecimal;

public record PlatformConfigBundle(
        String platformName,
        String supportWechat,
        String supportPhone,
        BigDecimal feeRate
) {
}
