package com.delta.player.repository;

import com.delta.player.entity.PlayerVoice;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerVoiceRepository extends JpaRepository<PlayerVoice, Long> {

    List<PlayerVoice> findByPlayerIdOrderBySortOrderAsc(Long playerId);
}
