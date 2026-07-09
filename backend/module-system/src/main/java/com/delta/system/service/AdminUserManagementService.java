package com.delta.system.service;

import com.delta.common.exception.BusinessException;
import com.delta.system.enums.UserRole;
import com.delta.system.enums.UserStatus;
import com.delta.system.entity.UserAccount;
import com.delta.system.repository.UserAccountRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 后台通用用户管理：状态切换、押金调整 */
@Service
public class AdminUserManagementService {

    private final UserAccountRepository userAccountRepository;

    public AdminUserManagementService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Transactional
    public UserAccount updateUserStatus(Long targetId, String status) {
        UserAccount user = userAccountRepository.findById(targetId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        user.setStatus(UserStatus.valueOf(status));
        user.setUpdatedAt(LocalDateTime.now());
        return userAccountRepository.save(user);
    }

    @Transactional
    public UserAccount updatePlayerDeposit(Long targetId, java.math.BigDecimal deposit) {
        UserAccount user = userAccountRepository.findById(targetId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        user.setDeposit(deposit == null ? java.math.BigDecimal.ZERO : deposit);
        user.setUpdatedAt(LocalDateTime.now());
        return userAccountRepository.save(user);
    }
}
