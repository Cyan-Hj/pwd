package com.delta.report.dto;

public record AuditServiceRecordRequest(
        boolean approved,
        String rejectReason
) {
}
