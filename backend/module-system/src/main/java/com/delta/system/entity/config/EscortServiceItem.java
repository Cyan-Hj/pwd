package com.delta.system.entity.config;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "escort_service_item")
public class EscortServiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "game_name", nullable = false, length = 50)
    private String gameName;

    @Column(nullable = false, length = 50)
    private String itemName;

    @Column(nullable = false)
    private BigDecimal defaultPrice;

    @Column(nullable = false)
    private Integer sortOrder;

    @Column(nullable = false)
    private Boolean enabled = true;
}
