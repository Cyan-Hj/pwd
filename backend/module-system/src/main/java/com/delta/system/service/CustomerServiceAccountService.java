package com.delta.system.service;

import com.delta.common.exception.BusinessException;
import com.delta.system.dto.CreateCustomerServiceRequest;
import com.delta.system.entity.UserAccount;
import com.delta.system.enums.UserRole;
import com.delta.system.enums.UserStatus;
import com.delta.system.repository.UserAccountRepository;
import com.delta.system.util.PhoneNormalizer;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 客服账号管理 */
@Service
public class CustomerServiceAccountService {

    private final UserAccountRepository userAccountRepository;

    public CustomerServiceAccountService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Transactional
    public UserAccount createCustomerService(CreateCustomerServiceRequest request) {
        String phone = PhoneNormalizer.normalize(request.phone());
        userAccountRepository.findByPhone(phone).ifPresent(user -> {
            throw new BusinessException("该手机号已存在");
        });
        UserAccount user = new UserAccount();
        user.setPhone(phone);
        user.setNickname(request.nickname());
        user.setRole(request.role());
        user.setStatus(UserStatus.ACTIVE);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        return userAccountRepository.save(user);
    }
}
