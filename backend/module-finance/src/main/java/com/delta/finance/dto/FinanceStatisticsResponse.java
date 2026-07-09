package com.delta.finance.dto;

import java.math.BigDecimal;
import java.util.List;

public record FinanceStatisticsResponse(
        // 顶部 KPI
        BigDecimal totalIncome,              // 平台净收入（分成后累加）
        BigDecimal totalWithdrawals,         // 已批准提现金额
        BigDecimal totalBossConsumption,     // 老板累计消费
        BigDecimal totalPlayerIncome,        // 陪玩师累计收入
        BigDecimal totalDeposit,             // 押金池
        BigDecimal pendingWithdrawalAmount,  // 待审提现金额
        long pendingWithdrawalCount,
        long settledRecordCount,

        // 收入结构（用于环形图）
        List<CategoryValue> incomeDistribution,

        // 月度收支柱状（用于对比图）
        List<MonthlyFlow> monthlyFlow
) {
    public record CategoryValue(String label, BigDecimal value) {}
    public record MonthlyFlow(String month, BigDecimal income, BigDecimal expense) {}
}
