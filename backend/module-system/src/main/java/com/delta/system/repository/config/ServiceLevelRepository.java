package com.delta.system.repository.config;

import com.delta.system.entity.config.ServiceLevel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceLevelRepository extends JpaRepository<ServiceLevel, Long> {

    List<ServiceLevel> findByEnabledTrueOrderBySortOrderAsc();

    List<ServiceLevel> findByGameName(String gameName);

    List<ServiceLevel> findByEnabledTrueAndGameNameOrderBySortOrderAsc(String gameName);
}
