package com.delta.system.port;

import java.math.BigDecimal;

/**
 * 陪玩师统计数据写入：供 module-player / module-report 在不直接碰 UserAccountRepository 的情况下
 * 更新评分和经营指标。
 */
public interface PlayerStatsCommands {
    void addIncome(Long playerId, BigDecimal income);
    void incrementOrderAndHours(Long playerId, BigDecimal hours);
    void updateRating(Long playerId, BigDecimal newRating, int newCount);
}
