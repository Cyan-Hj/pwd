package com.delta.player.dto;

import java.math.BigDecimal;
import java.util.List;

public record PlayerProfileResponse(
        Long id,
        String nickname,
        String avatar,
        String playerNo,
        String levelName,
        BigDecimal pricePerHour,
        Integer totalOrders,
        BigDecimal rating,
        String onlineStatus,
        String serviceRegion,
        String bio,
        String availableHours,
        List<String> serviceTags,
        List<?> voices,
        List<?> photos,
        List<?> reviews
) {
}
