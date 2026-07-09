package com.delta.report.dto;

import com.delta.report.enums.CustomerType;
import com.delta.report.enums.OrderType;
import com.delta.report.enums.ServiceMode;
import com.delta.report.enums.SubmitMode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateServiceRecordRequest(
        @NotBlank String bossInfo,
        Long bossId,
        @NotNull Long playerId,
        Long teammateId,
        String gameName,
        @NotNull OrderType orderType,
        @NotNull ServiceMode serviceMode,
        @NotBlank String serviceType,
        Long escortItemId,
        @NotBlank String serviceContent,
        String orderLevel,
        @NotNull @DecimalMin("0.01") BigDecimal pricePerHour,
        @NotNull @DecimalMin("0.01") BigDecimal serviceHours,
        @NotNull LocalDateTime serviceStartTime,
        @NotNull LocalDateTime serviceEndTime,
        String precaution,
        Long dispatcherId,
        @NotNull CustomerType customerType,
        String screenshotUrls,
        @NotNull SubmitMode submitMode,
        Long parentRecordId
) {
}
