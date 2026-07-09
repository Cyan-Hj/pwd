package com.delta.system.port;

import java.math.BigDecimal;

/**
 * 钱包账户查询：供 finance/report/player 模块在不直接依赖 UserAccountRepository 的情况下
 * 获取余额和累计字段。
 */
public interface WalletQueries {
    BigDecimal getAvailableBalance(Long userId);
    BigDecimal getTotalConsumption(Long userId);
}
