package com.delta.player.repository;

import com.delta.player.entity.Review;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByPlayerIdOrderByCreatedAtDesc(Long playerId);

    Optional<Review> findByServiceRecordIdAndBossId(Long serviceRecordId, Long bossId);
}
