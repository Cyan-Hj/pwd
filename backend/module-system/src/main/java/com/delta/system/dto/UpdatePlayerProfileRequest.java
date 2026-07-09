package com.delta.system.dto;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * 陪玩师资料更新请求。
 * <p>陪玩师自己更新（/players/me/profile）时只有 nickname / gender / bio / serviceRegion /
 * serviceTags / availableHours 六个字段生效；levelName 与 pricePerHour 只允许管理员
 * 通过 /management/players/{id} 修改。</p>
 */
public record UpdatePlayerProfileRequest(
        @NotBlank String nickname,
        String gender,
        String bio,
        String serviceRegion,
        String serviceTags,
        String availableHours,
        /** 陪玩等级名称，需与 service_level 字典一致；仅管理员可改 */
        String levelName,
        /** 时薪，元/小时；仅管理员可改 */
        BigDecimal pricePerHour
) {
}
