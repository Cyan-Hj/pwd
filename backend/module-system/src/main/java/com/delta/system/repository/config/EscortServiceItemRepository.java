package com.delta.system.repository.config;

import com.delta.system.entity.config.EscortServiceItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EscortServiceItemRepository extends JpaRepository<EscortServiceItem, Long> {

    List<EscortServiceItem> findByEnabledTrueOrderBySortOrder();

    List<EscortServiceItem> findByGameName(String gameName);

    List<EscortServiceItem> findByEnabledTrueAndGameNameOrderBySortOrder(String gameName);
}
