package com.delta.system.entity;

import com.delta.system.enums.UserRole;
import com.delta.system.enums.UserStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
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
@Table(name = "user_account")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20, unique = true)
    private String phone;

    @Column(length = 50)
    private String nickname;

    @Column(length = 255)
    private String avatar;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private UserStatus status;

    @Column(nullable = false)
    private Integer tokenVersion = 0;

    @Column(length = 32)
    private String playerNo;

    @Column(name = "level_name", length = 50)
    private String levelName;

    private BigDecimal pricePerHour;

    @Column(length = 16)
    private String gender;

    @Column(length = 255)
    private String bio;

    @Column(name = "service_region", length = 50)
    private String serviceRegion;

    @Column(length = 32)
    private String onlineStatus;

    @Column(length = 255)
    private String serviceTags;

    @Column(length = 255)
    private String availableHours;

    @Column(nullable = false)
    private BigDecimal totalIncome = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal availableBalance = BigDecimal.ZERO;

    @Column(nullable = false)
    private Integer totalOrders = 0;

    @Column(nullable = false)
    private BigDecimal totalServiceHours = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal rating = BigDecimal.ZERO;

    @Column(nullable = false)
    private Integer ratingCount = 0;

    /** 陪玩师押金 */
    @Column(nullable = false)
    private BigDecimal deposit = BigDecimal.ZERO;

    /** 老板 VIP 等级：VIP1 / VIP2 / VIP3 ... */
    @Column(name = "vip_level", length = 50)
    private String vipLevel;

    /** 老板客户分类：普通/优质/大客户 等 */
    @Column(name = "customer_category", length = 50)
    private String customerCategory;

    /** 老板累计消费金额 */
    @Column(name = "total_consumption", nullable = false)
    private BigDecimal totalConsumption = BigDecimal.ZERO;

    /** 管理员备注（老板/陪玩通用） */
    @Column(length = 500)
    private String remark;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(length = 255)
    private String password;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
