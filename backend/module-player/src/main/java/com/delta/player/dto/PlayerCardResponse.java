package com.delta.player.dto;

import java.math.BigDecimal;
import java.util.List;

public record PlayerCardResponse(
        Long id,
        String nickname,
        String avatar,
        String levelName,
        BigDecimal pricePerHour,
        BigDecimal rating,
        Integer totalOrders,
        String bio,
        String onlineStatus,
        List<String> serviceTags
) {
}
