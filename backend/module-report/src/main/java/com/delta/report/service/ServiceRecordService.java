package com.delta.report.service;

import com.delta.common.exception.BusinessException;
import com.delta.finance.service.FinanceService;
import com.delta.report.dto.AuditServiceRecordRequest;
import com.delta.report.dto.CreateServiceRecordRequest;
import com.delta.report.dto.UpdateServiceRecordRequest;
import com.delta.report.entity.ServiceRecord;
import com.delta.report.enums.OrderType;
import com.delta.report.enums.ServiceMode;
import com.delta.report.enums.ServiceRecordStatus;
import com.delta.report.enums.SubmitMode;
import com.delta.report.repository.ServiceRecordRepository;
import com.delta.system.entity.UserAccount;
import com.delta.system.enums.UserRole;
import com.delta.system.enums.UserStatus;
import com.delta.system.repository.UserAccountRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServiceRecordService {

    private final ServiceRecordRepository serviceRecordRepository;
    private final UserAccountRepository userAccountRepository;
    private final FinanceService financeService;

    public ServiceRecordService(ServiceRecordRepository serviceRecordRepository,
                                UserAccountRepository userAccountRepository,
                                FinanceService financeService) {
        this.serviceRecordRepository = serviceRecordRepository;
        this.userAccountRepository = userAccountRepository;
        this.financeService = financeService;
    }

    @Transactional
    public ServiceRecord create(Long operatorId, UserRole operatorRole, CreateServiceRecordRequest request) {
        UserAccount player = validatePlayerForRecord(operatorId, operatorRole, request.playerId());

        ServiceRecord serviceRecord = new ServiceRecord();
        applyRecordFields(serviceRecord, request.bossInfo(), request.bossId(), request.serviceType(), request.serviceContent(),
                request.orderLevel(), request.pricePerHour(), request.serviceHours(), request.serviceStartTime(), request.serviceEndTime(),
                request.precaution(), request.dispatcherId(), request.customerType().name(), request.screenshotUrls(), request.submitMode(), request.parentRecordId(),
                request.gameName(), request.orderType(), request.serviceMode(), request.teammateId(), request.escortItemId());
        serviceRecord.setOrderNo("SR" + System.currentTimeMillis());
        serviceRecord.setSubmittedBy(operatorId);
        serviceRecord.setPlayerId(player.getId());
        serviceRecord.setStatus(resolveInitialStatus(request.submitMode()));
        serviceRecord.setCreatedAt(LocalDateTime.now());
        serviceRecord.setUpdatedAt(LocalDateTime.now());
        if (request.submitMode() == SubmitMode.APPEND) {
            ServiceRecord parent = getById(request.parentRecordId());
            serviceRecord.setAccumulatedAmount(parent.getAccumulatedAmount() == null
                    ? parent.getTotalAmount().add(serviceRecord.getTotalAmount())
                    : parent.getAccumulatedAmount().add(serviceRecord.getTotalAmount()));
        } else {
            serviceRecord.setAccumulatedAmount(serviceRecord.getTotalAmount());
        }
        return serviceRecordRepository.save(serviceRecord);
    }

    public List<ServiceRecord> myRecords(Long playerId) {
        return serviceRecordRepository.findByPlayerId(playerId);
    }

    public ServiceRecord getDetail(Long operatorId, UserRole operatorRole, Long id) {
        ServiceRecord record = getById(id);
        if (operatorRole == UserRole.PLAYER && !record.getPlayerId().equals(operatorId)) {
            throw new BusinessException("无权查看该报单");
        }
        return record;
    }

    public List<ServiceRecord> pendingRecords() {
        return serviceRecordRepository.findByStatusIn(List.of(ServiceRecordStatus.AUDITING, ServiceRecordStatus.DRAFT));
    }

    public List<ServiceRecord> listAll() {
        return serviceRecordRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<ServiceRecord> bossOrders(Long bossId) {
        return serviceRecordRepository.findByBossIdAndStatus(bossId, ServiceRecordStatus.APPROVED);
    }

    @Transactional
    public ServiceRecord updateRejected(Long operatorId, UserRole operatorRole, Long id, UpdateServiceRecordRequest request) {
        ServiceRecord record = getById(id);
        if (record.getStatus() != ServiceRecordStatus.REJECTED && record.getStatus() != ServiceRecordStatus.APPENDABLE) {
            throw new BusinessException("当前报单不可修改重提");
        }
        if (operatorRole == UserRole.PLAYER && !record.getPlayerId().equals(operatorId)) {
            throw new BusinessException("陪玩师只能修改自己的报单");
        }

        UserAccount player = validatePlayerForRecord(operatorId, operatorRole, request.playerId());
        record.setPlayerId(player.getId());
        applyRecordFields(record, request.bossInfo(), request.bossId(), request.serviceType(), request.serviceContent(),
                request.orderLevel(), request.pricePerHour(), request.serviceHours(), request.serviceStartTime(), request.serviceEndTime(),
                request.precaution(), request.dispatcherId(), request.customerType().name(), request.screenshotUrls(), request.submitMode(), request.parentRecordId(),
                request.gameName(), request.orderType(), request.serviceMode(), request.teammateId(), request.escortItemId());
        record.setStatus(resolveInitialStatus(request.submitMode()));
        record.setRejectReason(null);
        record.setAuditedAt(null);
        record.setAuditedBy(null);
        record.setActualIncomeAmount(null);
        record.setUpdatedAt(LocalDateTime.now());
        return serviceRecordRepository.save(record);
    }

    @Transactional
    public ServiceRecord audit(Long auditorId, AuditServiceRecordRequest request, Long recordId) {
        ServiceRecord record = getById(recordId);
        if (record.getStatus() != ServiceRecordStatus.AUDITING && record.getStatus() != ServiceRecordStatus.DRAFT) {
            throw new BusinessException("当前报单不可重复审核");
        }

        if (request.approved()) {
            if (record.getSubmitMode() == SubmitMode.DRAFT) {
                record.setStatus(ServiceRecordStatus.APPENDABLE);
            } else {
                record.setStatus(ServiceRecordStatus.APPROVED);
                record.setRejectReason(null);
                record.setActualIncomeAmount(financeService.settle(
                        record.getId(),
                        record.getPlayerId(),
                        record.getTotalAmount(),
                        record.getServiceHours()
                ));
                if (record.getBossId() != null) {
                    financeService.consumeBossBalance(record.getBossId(), record.getId(), record.getTotalAmount(), "服务结算扣费");
                }
            }
        } else {
            if (request.rejectReason() == null || request.rejectReason().isBlank()) {
                throw new BusinessException("驳回原因不能为空");
            }
            record.setStatus(ServiceRecordStatus.REJECTED);
            record.setRejectReason(request.rejectReason());
        }
        record.setAuditedBy(auditorId);
        record.setAuditedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        return serviceRecordRepository.save(record);
    }

    @Transactional
    public List<ServiceRecord> batchApprove(Long auditorId, List<Long> ids) {
        return ids.stream().map(id -> audit(auditorId, new AuditServiceRecordRequest(true, ""), id)).toList();
    }

    private UserAccount validatePlayerForRecord(Long operatorId, UserRole operatorRole, Long playerId) {
        if (operatorRole != UserRole.PLAYER && operatorRole != UserRole.CUSTOMER_SERVICE) {
            throw new BusinessException("当前角色不能提交报单");
        }
        UserAccount player = userAccountRepository.findById(playerId)
                .orElseThrow(() -> new BusinessException("陪玩师不存在"));
        if (player.getRole() != UserRole.PLAYER || player.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException("陪玩师不可报单");
        }
        if (operatorRole == UserRole.PLAYER && !player.getId().equals(operatorId)) {
            throw new BusinessException("陪玩师只能提交自己的报单");
        }
        return player;
    }

    private ServiceRecord getById(Long id) {
        return serviceRecordRepository.findById(id)
                .orElseThrow(() -> new BusinessException("报单不存在"));
    }

    private ServiceRecordStatus resolveInitialStatus(SubmitMode submitMode) {
        return submitMode == SubmitMode.DRAFT ? ServiceRecordStatus.DRAFT : ServiceRecordStatus.AUDITING;
    }

    private void applyRecordFields(ServiceRecord record,
                                   String bossInfo,
                                   Long bossId,
                                   String serviceType,
                                   String serviceContent,
                                   String orderLevel,
                                   BigDecimal pricePerHour,
                                   BigDecimal serviceHours,
                                   LocalDateTime serviceStartTime,
                                   LocalDateTime serviceEndTime,
                                   String precaution,
                                   Long dispatcherId,
                                   String customerType,
                                   String screenshotUrls,
                                   SubmitMode submitMode,
                                   Long parentRecordId,
                                   String gameName,
                                   OrderType orderType,
                                   ServiceMode serviceMode,
                                   Long teammateId,
                                   Long escortItemId) {
        record.setBossInfo(bossInfo);
        record.setBossId(bossId);
        record.setServiceType(serviceType);
        record.setServiceContent(serviceContent);
        record.setOrderLevel(orderLevel);
        record.setPricePerHour(pricePerHour);
        record.setServiceHours(serviceHours);
        record.setTotalAmount(pricePerHour.multiply(serviceHours));
        record.setServiceStartTime(serviceStartTime);
        record.setServiceEndTime(serviceEndTime);
        record.setPrecaution(precaution);
        record.setDispatcherId(dispatcherId);
        record.setCustomerType(com.delta.report.enums.CustomerType.valueOf(customerType));
        record.setScreenshotUrls(screenshotUrls);
        record.setSubmitMode(submitMode);
        record.setParentRecordId(parentRecordId);
        record.setGameName(gameName);
        record.setOrderType(orderType);
        record.setServiceMode(serviceMode);
        record.setTeammateId(teammateId);
        record.setEscortItemId(escortItemId);
    }
}
