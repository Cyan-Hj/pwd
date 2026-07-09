package com.delta.system.service;

import com.delta.system.entity.OperationLog;
import com.delta.system.repository.OperationLogRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OperationLogService {

    private final OperationLogRepository operationLogRepository;

    public OperationLogService(OperationLogRepository operationLogRepository) {
        this.operationLogRepository = operationLogRepository;
    }

    @Transactional
    public void log(Long operatorId, String operatorRole, String action, String detailText) {
        OperationLog log = new OperationLog();
        log.setOperatorId(operatorId);
        log.setOperatorRole(operatorRole);
        log.setAction(action);
        log.setDetailText(detailText);
        log.setCreatedAt(LocalDateTime.now());
        operationLogRepository.save(log);
    }

    public List<OperationLog> listAll() {
        return operationLogRepository.findAllByOrderByCreatedAtDesc();
    }
}
