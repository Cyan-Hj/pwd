package com.delta.system.port;

/**
 * 陪玩师账户查询：供 report/finance/player 模块在不直接依赖 UserAccountRepository 的情况下
 * 查询陪玩师信息。
 */
public interface PlayerQueries {
    boolean isActivePlayer(Long playerId);
    Long getPlayerOwnerId(Long playerId);
}
