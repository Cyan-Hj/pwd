package com.delta.finance.repository;

import com.delta.finance.entity.WithdrawalRequest;
import com.delta.finance.enums.WithdrawalStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WithdrawalRequestRepository extends JpaRepository<WithdrawalRequest, Long> {

    List<WithdrawalRequest> findByPlayerIdOrderByCreatedAtDesc(Long playerId);

    List<WithdrawalRequest> findByStatusOrderByCreatedAtDesc(WithdrawalStatus status);
}
