package com.delta.system.service;

import com.delta.common.exception.BusinessException;
import com.delta.common.security.LoginUser;
import com.delta.system.dto.UpdatePlayerProfileRequest;
import com.delta.system.entity.UserAccount;
import com.delta.system.enums.UserRole;
import com.delta.system.enums.UserStatus;
import com.delta.system.repository.UserAccountRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 陪玩师账号管理：入驻审核、资料维护、状态切换、陪玩查询 */
@Service
public class PlayerAccountService {

    private final UserAccountRepository userAccountRepository;

    public PlayerAccountService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    public List<UserAccount> listPendingPlayers() {
        return userAccountRepository.findByRoleAndStatus(UserRole.PLAYER, UserStatus.PENDING);
    }

    @Transactional
    public UserAccount approvePlayer(Long userId) {
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        if (user.getRole() != UserRole.PLAYER) {
            throw new BusinessException("仅陪玩师可审核");
        }
        user.setStatus(UserStatus.ACTIVE);
        user.setUpdatedAt(LocalDateTime.now());
        return userAccountRepository.save(user);
    }

    @Transactional
    public UserAccount updatePlayerProfile(LoginUser loginUser, UpdatePlayerProfileRequest request) {
        UserAccount user = userAccountRepository.findById(loginUser.userId())
                .orElseThrow(() -> new BusinessException("用户不存在"));
        if (user.getRole() != UserRole.PLAYER) {
            throw new BusinessException("仅陪玩师可编辑资料");
        }
        user.setNickname(request.nickname());
        user.setGender(request.gender());
        user.setBio(request.bio());
        user.setServiceRegion(request.serviceRegion());
        user.setServiceTags(request.serviceTags());
        user.setAvailableHours(request.availableHours());
        user.setUpdatedAt(LocalDateTime.now());
        return userAccountRepository.save(user);
    }

    @Transactional
    public UserAccount updatePlayerAdmin(Long targetId, UpdatePlayerProfileRequest request) {
        UserAccount user = userAccountRepository.findById(targetId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        user.setNickname(request.nickname());
        user.setGender(request.gender());
        user.setBio(request.bio());
        user.setServiceRegion(request.serviceRegion());
        user.setServiceTags(request.serviceTags());
        user.setAvailableHours(request.availableHours());
        if (request.levelName() != null) user.setLevelName(request.levelName());
        if (request.pricePerHour() != null) user.setPricePerHour(request.pricePerHour());
        user.setUpdatedAt(LocalDateTime.now());
        return userAccountRepository.save(user);
    }
}
