package com.delta.system.repository;

import com.delta.system.entity.OperationLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperationLogRepository extends JpaRepository<OperationLog, Long> {

    List<OperationLog> findAllByOrderByCreatedAtDesc();
}
