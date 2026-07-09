package com.delta.system.repository.config;

import com.delta.system.entity.config.ReviewTagConfig;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewTagConfigRepository extends JpaRepository<ReviewTagConfig, Long> {

    List<ReviewTagConfig> findByEnabledTrueOrderBySortOrderAsc();
}
