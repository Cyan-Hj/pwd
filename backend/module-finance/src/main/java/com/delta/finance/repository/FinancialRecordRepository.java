package com.delta.finance.repository;

import com.delta.finance.entity.FinancialRecord;
import com.delta.finance.enums.FinancialRecordType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    List<FinancialRecord> findByPlayerId(Long playerId);

    List<FinancialRecord> findByBossId(Long bossId);

    long countByType(FinancialRecordType type);
}
