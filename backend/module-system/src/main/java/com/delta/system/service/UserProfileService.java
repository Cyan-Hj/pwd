package com.delta.system.service;

import com.delta.common.security.LoginUser;
import com.delta.system.entity.UserAccount;
import com.delta.system.enums.UserRole;
import com.delta.system.repository.UserAccountRepository;
import com.delta.system.util.PhoneNormalizer;
import com.delta.common.exception.BusinessException;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 用户自身资料与密码维护：昵称 / 密码 / 基本数据查询 */
@Service
public class UserProfileService {

    private final UserAccountRepository userAccountRepository;

    public UserProfileService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    public UserAccount getById(Long id) {
        return userAccountRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
    }

    public UserAccount getByPhone(String phone) {
        return userAccountRepository.findByPhone(PhoneNormalizer.normalize(phone))
                .orElseThrow(() -> new BusinessException("用户不存在"));
    }

    @Transactional
    public UserAccount updateNickname(LoginUser loginUser, String nickname) {
        UserAccount user = getById(loginUser.userId());
        user.setNickname(nickname);
        user.setUpdatedAt(LocalDateTime.now());
        return userAccountRepository.save(user);
    }

    @Transactional
    public UserAccount updatePassword(Long userId, String encodedPassword) {
        UserAccount user = getById(userId);
        user.setPassword(encodedPassword);
        user.setUpdatedAt(LocalDateTime.now());
        return userAccountRepository.save(user);
    }
}
