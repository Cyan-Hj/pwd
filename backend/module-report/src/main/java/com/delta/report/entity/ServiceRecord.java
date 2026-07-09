package com.delta.report.entity;

import com.delta.report.enums.CustomerType;
import com.delta.report.enums.OrderType;
import com.delta.report.enums.ServiceMode;
import com.delta.report.enums.ServiceRecordStatus;
import com.delta.report.enums.SubmitMode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "service_record")
public class ServiceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 32)
    private String orderNo;

    @Column(length = 50)
    private String gameName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private OrderType orderType = OrderType.COMPANION;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ServiceMode serviceMode = ServiceMode.SOLO;

    @Column(nullable = false)
    private Long submittedBy;

    @Column(nullable = false, length = 255)
    private String bossInfo;

    private Long bossId;

    @Column(nullable = false)
    private Long playerId;

    private Long teammateId;

    @Column(nullable = false, length = 50)
    private String serviceType;

    private Long escortItemId;

    @Column(nullable = false, length = 255)
    private String serviceContent;

    @Column(length = 50)
    private String orderLevel;

    @Column(nullable = false)
    private BigDecimal pricePerHour;

    @Column(nullable = false)
    private BigDecimal serviceHours;

    @Column(nullable = false)
    private BigDecimal totalAmount;

    @Column(nullable = false)
    private LocalDateTime serviceStartTime;

    @Column(nullable = false)
    private LocalDateTime serviceEndTime;

    @Column(length = 255)
    private String precaution;

    private Long dispatcherId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private CustomerType customerType;

    @Column(columnDefinition = "TEXT")
    private String screenshotUrls;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private SubmitMode submitMode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ServiceRecordStatus status;

    @Column(length = 255)
    private String rejectReason;

    private Long parentRecordId;

    private BigDecimal accumulatedAmount;

    private Long auditedBy;

    private LocalDateTime auditedAt;

    private BigDecimal actualIncomeAmount;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
