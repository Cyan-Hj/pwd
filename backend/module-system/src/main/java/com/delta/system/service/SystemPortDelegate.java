package com.delta.system.service;

import com.delta.system.entity.UserAccount;
import com.delta.system.port.WalletCommands;
import com.delta.system.port.WalletQueries;
import com.delta.system.port.PlayerQueries;
import com.delta.system.port.PlayerStatsCommands;
import com.delta.system.repository.UserAccountRepository;
import com.delta.system.enums.UserRole;
import com.delta.system.enums.UserStatus;
import com.delta.common.exception.BusinessException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

/**
 * 对模块外暴露的系统能力实现：所有跨模块依赖只应通过这些 port 调用，不应直接碰
 * UserAccountRepository / UserAccount Entity。
 */
@Service
public class SystemPortDelegate implements WalletQueries, WalletCommands, PlayerQueries, PlayerStatsCommands {

    private final UserAccountRepository userAccountRepository;

    public SystemPortDelegate(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    // ---- WalletQueries ----
    @Override
    public BigDecimal getAvailableBalance(Long userId) {
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        return user.getAvailableBalance() == null ? BigDecimal.ZERO : user.getAvailableBalance();
    }

    @Override
    public BigDecimal getTotalConsumption(Long userId) {
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        return user.getTotalConsumption() == null ? BigDecimal.ZERO : user.getTotalConsumption();
    }

    // ---- WalletCommands ----
    @Override
    public void adjustBalance(Long userId, BigDecimal delta) {
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        BigDecimal current = user.getAvailableBalance() == null ? BigDecimal.ZERO : user.getAvailableBalance();
        BigDecimal next = current.add(delta == null ? BigDecimal.ZERO : delta);
        if (next.signum() < 0) {
            throw new BusinessException("余额不足");
        }
        user.setAvailableBalance(next);
        user.setTotalConsumption(user.getTotalConsumption().add(delta.max(BigDecimal.ZERO)));
        userAccountRepository.save(user);
    }

    // ---- PlayerQueries ----
    @Override
    public boolean isActivePlayer(Long playerId) {
        UserAccount user = userAccountRepository.findById(playerId)
                .orElseThrow(() -> new BusinessException("陪玩师不存在"));
        return user.getRole() == UserRole.PLAYER && user.getStatus() == UserStatus.ACTIVE;
    }

    @Override
    public Long getPlayerOwnerId(Long playerId) {
        UserAccount user = userAccountRepository.findById(playerId)
                .orElseThrow(() -> new BusinessException("陪玩师不存在"));
        return user.getId();
    }

    // ---- PlayerStatsCommands ----
    @Override
    public void addIncome(Long playerId, BigDecimal income) {
        UserAccount user = userAccountRepository.findById(playerId)
                .orElseThrow(() -> new BusinessException("陪玩师不存在"));
        user.setTotalIncome(user.getTotalIncome().add(income));
        user.setAvailableBalance(user.getAvailableBalance().add(income));
        userAccountRepository.save(user);
    }

    @Override
    public void incrementOrderAndHours(Long playerId, BigDecimal hours) {
        UserAccount user = userAccountRepository.findById(playerId)
                .orElseThrow(() -> new BusinessException("陪玩师不存在"));
        user.setTotalOrders(user.getTotalOrders() + 1);
        user.setTotalServiceHours(user.getTotalServiceHours().add(hours));
        userAccountRepository.save(user);
    }

    @Override
    public void updateRating(Long playerId, BigDecimal newRating, int newCount) {
        UserAccount user = userAccountRepository.findById(playerId)
                .orElseThrow(() -> new BusinessException("陪玩师不存在"));
        user.setRating(newRating);
        user.setRatingCount(newCount);
        userAccountRepository.save(user);
    }
}
