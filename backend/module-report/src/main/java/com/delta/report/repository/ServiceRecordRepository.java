package com.delta.report.repository;

import com.delta.report.entity.ServiceRecord;
import com.delta.report.enums.ServiceRecordStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceRecordRepository extends JpaRepository<ServiceRecord, Long> {

    List<ServiceRecord> findByStatus(ServiceRecordStatus status);

    List<ServiceRecord> findByStatusIn(List<ServiceRecordStatus> statuses);

    List<ServiceRecord> findByPlayerId(Long playerId);

    List<ServiceRecord> findByBossIdAndStatus(Long bossId, ServiceRecordStatus status);

    List<ServiceRecord> findAllByOrderByCreatedAtDesc();
}
