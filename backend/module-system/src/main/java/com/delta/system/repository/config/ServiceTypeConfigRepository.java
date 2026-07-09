package com.delta.system.repository.config;

import com.delta.system.entity.config.ServiceTypeConfig;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceTypeConfigRepository extends JpaRepository<ServiceTypeConfig, Long> {

    List<ServiceTypeConfig> findByEnabledTrueOrderBySortOrderAsc();
}
