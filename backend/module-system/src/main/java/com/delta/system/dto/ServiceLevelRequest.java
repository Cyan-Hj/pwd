package com.delta.system.dto;

import java.math.BigDecimal;

public record ServiceLevelRequest(String gameName, String levelName, BigDecimal defaultPrice, String icon, Integer sortOrder, Boolean enabled) {
}
