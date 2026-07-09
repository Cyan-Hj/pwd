package com.delta.player.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "review")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long serviceRecordId;

    @Column(nullable = false)
    private Long bossId;

    @Column(nullable = false)
    private Long playerId;

    @Column(nullable = false)
    private Integer rating;

    @Column(length = 500)
    private String content;

    @Column(length = 255)
    private String tags;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
