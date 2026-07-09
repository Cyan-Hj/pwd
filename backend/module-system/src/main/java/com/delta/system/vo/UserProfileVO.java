package com.delta.system.vo;

import java.math.BigDecimal;

/**
 * 对外用户资料视图，不包含 password/tokenVersion 等内部字段。
 */
public record UserProfileVO(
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
) {}
