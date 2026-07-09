package com.delta.system.dto;

import java.math.BigDecimal;

public record UserManagementRow(
        Long id,
        String phone,
        String nickname,
        String role,
        String status,
        String playerNo,
        String levelName,
        BigDecimal pricePerHour,
        String serviceRegion,
        String serviceTags,
        String availableHours,
        String gender,
        String bio,
        String onlineStatus,
        Integer totalOrders,
        BigDecimal totalIncome,
        BigDecimal availableBalance,
        BigDecimal rating,
        BigDecimal deposit,
        String vipLevel,
        String customerCategory,
        BigDecimal totalConsumption,
        String remark
) {
}
