package com.delta.system.service;

import com.delta.common.exception.BusinessException;
import com.delta.system.dto.BossAdminUpdateRequest;
import com.delta.system.entity.UserAccount;
import com.delta.system.enums.UserRole;
import com.delta.system.repository.UserAccountRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 老板账号管理：资料编辑、余额调整 */
@Service
public class BossAccountService {

    private final UserAccountRepository userAccountRepository;

    public BossAccountService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Transactional
    public UserAccount updateBossAdmin(Long targetId, BossAdminUpdateRequest request) {
        UserAccount user = userAccountRepository.findById(targetId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        if (request.nickname() != null) user.setNickname(request.nickname());
        if (request.vipLevel() != null) user.setVipLevel(request.vipLevel());
        if (request.customerCategory() != null) user.setCustomerCategory(request.customerCategory());
        if (request.remark() != null) user.setRemark(request.remark());
        user.setUpdatedAt(LocalDateTime.now());
        return userAccountRepository.save(user);
    }

    @Transactional
    public UserAccount adjustBossBalance(Long targetId, BigDecimal delta) {
        UserAccount user = userAccountRepository.findById(targetId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        if (user.getRole() != UserRole.BOSS) {
            throw new BusinessException("仅老板账号可调整预存余额");
        }
        BigDecimal current = user.getAvailableBalance() == null ? BigDecimal.ZERO : user.getAvailableBalance();
        BigDecimal next = current.add(delta == null ? BigDecimal.ZERO : delta);
        if (next.signum() < 0) {
            throw new BusinessException("扣款金额超过当前余额");
        }
        user.setAvailableBalance(next);
        user.setUpdatedAt(LocalDateTime.now());
        return userAccountRepository.save(user);
    }
}
