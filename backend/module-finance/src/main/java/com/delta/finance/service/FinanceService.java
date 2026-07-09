package com.delta.finance.service;

import com.delta.common.exception.BusinessException;
import com.delta.finance.dto.FinanceStatisticsResponse;
import com.delta.finance.dto.ReviewWithdrawalRequest;
import com.delta.finance.dto.WithdrawRequest;
import com.delta.finance.entity.FinancialRecord;
import com.delta.finance.entity.WithdrawalRequest;
import com.delta.finance.enums.FinancialRecordType;
import com.delta.finance.enums.WithdrawalStatus;
import com.delta.finance.repository.FinancialRecordRepository;
import com.delta.finance.repository.WithdrawalRequestRepository;
import com.delta.system.entity.UserAccount;
import com.delta.system.repository.UserAccountRepository;
import com.delta.system.service.config.PlatformConfigService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FinanceService {

    private static final BigDecimal PLATFORM_RATE = new BigDecimal("0.20");

    private final FinancialRecordRepository financialRecordRepository;
    private final WithdrawalRequestRepository withdrawalRequestRepository;
    private final UserAccountRepository userAccountRepository;
    private final PlatformConfigService platformConfigService;

    public FinanceService(FinancialRecordRepository financialRecordRepository,
                          WithdrawalRequestRepository withdrawalRequestRepository,
                          UserAccountRepository userAccountRepository,
                          PlatformConfigService platformConfigService) {
        this.financialRecordRepository = financialRecordRepository;
        this.withdrawalRequestRepository = withdrawalRequestRepository;
        this.userAccountRepository = userAccountRepository;
        this.platformConfigService = platformConfigService;
    }

    private BigDecimal platformRate() {
        try {
            BigDecimal rate = new BigDecimal(platformConfigService.getConfigValue("platform.fee_rate"));
            if (rate.compareTo(BigDecimal.ZERO) < 0 || rate.compareTo(BigDecimal.ONE) > 0) {
                return PLATFORM_RATE;
            }
            return rate;
        } catch (Exception ignored) {
            return PLATFORM_RATE;
        }
    }

    @Transactional
    public BigDecimal settle(Long serviceRecordId, Long playerId, BigDecimal totalAmount, BigDecimal serviceHours) {
        BigDecimal income = totalAmount.multiply(BigDecimal.ONE.subtract(platformRate()));

        FinancialRecord record = new FinancialRecord();
        record.setServiceRecordId(serviceRecordId);
        record.setPlayerId(playerId);
        record.setType(FinancialRecordType.INCOME);
        record.setAmount(income);
        record.setDescription("报单审核通过结算");
        record.setCreatedAt(LocalDateTime.now());

        UserAccount player = userAccountRepository.findById(playerId).orElseThrow();
        player.setTotalIncome(player.getTotalIncome().add(income));
        player.setAvailableBalance(player.getAvailableBalance().add(income));
        player.setTotalOrders(player.getTotalOrders() + 1);
        player.setTotalServiceHours(player.getTotalServiceHours().add(serviceHours));
        record.setBalanceAfter(player.getAvailableBalance());
        financialRecordRepository.save(record);
        userAccountRepository.save(player);

        return income;
    }

    @Transactional
    public void consumeBossBalance(Long bossId, Long serviceRecordId, BigDecimal amount, String description) {
        UserAccount boss = userAccountRepository.findById(bossId).orElseThrow();
        if (boss.getAvailableBalance().compareTo(amount) < 0) {
            throw new BusinessException("老板余额不足，无法完成扣费");
        }
        boss.setAvailableBalance(boss.getAvailableBalance().subtract(amount));
        boss.setTotalConsumption(boss.getTotalConsumption().add(amount));
        userAccountRepository.save(boss);

        FinancialRecord record = new FinancialRecord();
        record.setServiceRecordId(serviceRecordId);
        record.setPlayerId(0L);
        record.setBossId(bossId);
        record.setType(FinancialRecordType.CONSUME);
        record.setAmount(amount);
        record.setDescription(description);
        record.setBalanceAfter(boss.getAvailableBalance());
        record.setCreatedAt(LocalDateTime.now());
        financialRecordRepository.save(record);
    }

    @Transactional
    public WithdrawalRequest withdraw(Long playerId, WithdrawRequest request) {
        UserAccount player = userAccountRepository.findById(playerId).orElseThrow();
        if (player.getAvailableBalance().compareTo(request.amount()) < 0) {
            throw new BusinessException("可提现余额不足");
        }
        player.setAvailableBalance(player.getAvailableBalance().subtract(request.amount()));
        userAccountRepository.save(player);

        WithdrawalRequest withdrawal = new WithdrawalRequest();
        withdrawal.setPlayerId(playerId);
        withdrawal.setAmount(request.amount());
        withdrawal.setStatus(WithdrawalStatus.PENDING);
        withdrawal.setRemark(request.remark());
        withdrawal.setCreatedAt(LocalDateTime.now());
        withdrawalRequestRepository.save(withdrawal);

        FinancialRecord record = new FinancialRecord();
        record.setServiceRecordId(0L);
        record.setPlayerId(playerId);
        record.setType(FinancialRecordType.WITHDRAWAL);
        record.setAmount(request.amount().negate());
        record.setDescription("提现申请");
        record.setBalanceAfter(player.getAvailableBalance());
        record.setCreatedAt(LocalDateTime.now());
        financialRecordRepository.save(record);

        return withdrawal;
    }

    @Transactional
    public WithdrawalRequest reviewWithdrawal(Long adminId, Long id, ReviewWithdrawalRequest request) {
        WithdrawalRequest withdrawal = withdrawalRequestRepository.findById(id).orElseThrow();
        if (withdrawal.getStatus() != WithdrawalStatus.PENDING) {
            throw new BusinessException("当前提现单已处理");
        }
        withdrawal.setStatus(request.approved() ? WithdrawalStatus.APPROVED : WithdrawalStatus.REJECTED);
        withdrawal.setRemark(request.remark());
        withdrawal.setReviewedBy(adminId);
        withdrawal.setReviewedAt(LocalDateTime.now());

        if (!request.approved()) {
            UserAccount player = userAccountRepository.findById(withdrawal.getPlayerId()).orElseThrow();
            player.setAvailableBalance(player.getAvailableBalance().add(withdrawal.getAmount()));
            userAccountRepository.save(player);
        }

        return withdrawalRequestRepository.save(withdrawal);
    }

    public List<FinancialRecord> myRecords(Long playerId) {
        return financialRecordRepository.findByPlayerId(playerId);
    }

    public List<WithdrawalRequest> myWithdrawals(Long playerId) {
        return withdrawalRequestRepository.findByPlayerIdOrderByCreatedAtDesc(playerId);
    }

    public List<WithdrawalRequest> pendingWithdrawals() {
        return withdrawalRequestRepository.findByStatusOrderByCreatedAtDesc(WithdrawalStatus.PENDING);
    }

    public List<FinancialRecord> bossRecords(Long bossId) {
        return financialRecordRepository.findByBossId(bossId);
    }

    public FinanceStatisticsResponse statistics() {
        java.util.List<FinancialRecord> all = financialRecordRepository.findAll();

        BigDecimal totalIncome = all.stream()
                .filter(record -> record.getType() == FinancialRecordType.INCOME)
                .map(FinancialRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalBossConsumption = all.stream()
                .filter(record -> record.getType() == FinancialRecordType.CONSUME)
                .map(FinancialRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal platformNetIncome = totalBossConsumption.subtract(totalIncome).max(BigDecimal.ZERO);

        java.util.List<WithdrawalRequest> allWithdrawals = withdrawalRequestRepository.findAll();
        BigDecimal totalWithdrawals = allWithdrawals.stream()
                .filter(item -> item.getStatus() == WithdrawalStatus.APPROVED)
                .map(WithdrawalRequest::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal pendingWithdrawAmount = allWithdrawals.stream()
                .filter(item -> item.getStatus() == WithdrawalStatus.PENDING)
                .map(WithdrawalRequest::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long pendingWithdrawCount = allWithdrawals.stream()
                .filter(item -> item.getStatus() == WithdrawalStatus.PENDING).count();

        BigDecimal totalDeposit = userAccountRepository.findAll().stream()
                .map(u -> u.getDeposit() == null ? BigDecimal.ZERO : u.getDeposit())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 收入结构：平台分成 / 陪玩收入 / 押金留存
        java.util.List<FinanceStatisticsResponse.CategoryValue> distribution = java.util.List.of(
                new FinanceStatisticsResponse.CategoryValue("平台分成", platformNetIncome),
                new FinanceStatisticsResponse.CategoryValue("陪玩收入", totalIncome),
                new FinanceStatisticsResponse.CategoryValue("押金留存", totalDeposit)
        );

        // 月度收支：按月聚合（收入=CONSUME 老板下单；支出=WITHDRAWAL）
        java.util.Map<String, BigDecimal[]> monthMap = new java.util.LinkedHashMap<>();
        for (FinancialRecord record : all) {
            String month = record.getCreatedAt().getYear() + "-" + String.format("%02d", record.getCreatedAt().getMonthValue());
            BigDecimal[] cell = monthMap.computeIfAbsent(month, k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            if (record.getType() == FinancialRecordType.CONSUME) {
                cell[0] = cell[0].add(record.getAmount());
            } else if (record.getType() == FinancialRecordType.WITHDRAWAL) {
                cell[1] = cell[1].add(record.getAmount().abs());
            }
        }
        java.util.List<FinanceStatisticsResponse.MonthlyFlow> monthlyFlow = monthMap.entrySet().stream()
                .sorted(java.util.Map.Entry.comparingByKey())
                .map(e -> new FinanceStatisticsResponse.MonthlyFlow(e.getKey(), e.getValue()[0], e.getValue()[1]))
                .toList();

        return new FinanceStatisticsResponse(
                platformNetIncome,
                totalWithdrawals,
                totalBossConsumption,
                totalIncome,
                totalDeposit,
                pendingWithdrawAmount,
                pendingWithdrawCount,
                financialRecordRepository.countByType(FinancialRecordType.INCOME),
                distribution,
                monthlyFlow
        );
    }
}
