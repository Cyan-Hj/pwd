package com.delta.player.repository;

import com.delta.player.entity.PlayerPhoto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerPhotoRepository extends JpaRepository<PlayerPhoto, Long> {

    List<PlayerPhoto> findByPlayerIdOrderBySortOrderAsc(Long playerId);
}
