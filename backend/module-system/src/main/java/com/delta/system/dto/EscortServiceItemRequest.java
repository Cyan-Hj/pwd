package com.delta.system.dto;

import java.math.BigDecimal;

public record EscortServiceItemRequest(
        String gameName,
        String itemName,
        BigDecimal defaultPrice,
        Integer sortOrder,
        Boolean enabled
) {
}
