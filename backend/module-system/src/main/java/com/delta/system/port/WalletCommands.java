package com.delta.system.port;

/**
 * 钱包写入：供 finance 模块在结算/提现/充值/扣费时增量更新余额。
 */
public interface WalletCommands {
    /**
     * 正数 = 增加余额 / 负数 = 减少余额。
     * @throws com.delta.common.exception.BusinessException 余额不足
     */
    void adjustBalance(Long userId, java.math.BigDecimal delta);
}
