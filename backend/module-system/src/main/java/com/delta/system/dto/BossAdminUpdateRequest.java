package com.delta.system.dto;

import jakarta.validation.constraints.Size;

public record BossAdminUpdateRequest(
        @Size(max = 50) String nickname,
        @Size(max = 50) String vipLevel,
        @Size(max = 50) String customerCategory,
        @Size(max = 500) String remark
) {}
