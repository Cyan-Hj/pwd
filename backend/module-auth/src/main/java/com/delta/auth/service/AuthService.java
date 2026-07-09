package com.delta.auth.service;

import com.delta.auth.dto.LoginRequest;
import com.delta.auth.dto.LoginResponse;
import com.delta.auth.dto.SendCodeRequest;
import com.delta.common.config.SmsProperties;
import com.delta.common.exception.BusinessException;
import com.delta.common.security.JwtTokenProvider;
import com.delta.system.entity.UserAccount;
import com.delta.system.enums.UserRole;
import com.delta.system.enums.UserStatus;
import com.delta.system.repository.UserAccountRepository;
import com.delta.system.util.PhoneNormalizer;
import java.time.LocalDateTime;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final SmsProperties smsProperties;
    private final UserAccountRepository userAccountRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthService(SmsProperties smsProperties,
                       UserAccountRepository userAccountRepository,
                       JwtTokenProvider jwtTokenProvider,
                       PasswordEncoder passwordEncoder) {
        this.smsProperties = smsProperties;
        this.userAccountRepository = userAccountRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = passwordEncoder;
    }

    public void sendCode(SendCodeRequest request) {
        if (!smsProperties.mockEnabled()) {
            throw new BusinessException("当前仅支持 mock 验证码");
        }
        PhoneNormalizer.normalize(request.phone());
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        String phone = PhoneNormalizer.normalize(request.phone());
        LoginRequest normalized = new LoginRequest(phone, request.code(), request.password(), request.role());
        if (normalized.password() != null && !normalized.password().isBlank()) {
            validateNoWhitespace(normalized.password(), "密码");
            return loginByPassword(normalized);
        }
        if (normalized.code() != null && !normalized.code().isBlank()) {
            return loginByCode(normalized);
        }
        throw new BusinessException("请输入验证码或密码");
    }

    private LoginResponse loginByPassword(LoginRequest request) {
        UserAccount user = userAccountRepository.findByPhone(request.phone())
                .orElseThrow(() -> new BusinessException("账号不存在或密码错误"));
        if (user.getPassword() == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException("账号不存在或密码错误");
        }
        String token = jwtTokenProvider.createToken(user.getId(), user.getRole().name(), user.getTokenVersion());
        return new LoginResponse(user.getId(), user.getRole().name(), token, user.getStatus().name());
    }

    private LoginResponse loginByCode(LoginRequest request) {
        if (!smsProperties.mockCode().equals(request.code())) {
            throw new BusinessException("验证码错误");
        }

        UserAccount user = userAccountRepository.findByPhone(request.phone())
                .orElseGet(() -> register(request.phone(), UserRole.PLAYER));

        String token = jwtTokenProvider.createToken(user.getId(), user.getRole().name(), user.getTokenVersion());
        return new LoginResponse(user.getId(), user.getRole().name(), token, user.getStatus().name());
    }

    private void validateNoWhitespace(String value, String fieldName) {
        if (value != null && value.matches(".*\\s+.*")) {
            throw new BusinessException(fieldName + "不能包含空格、Tab 或换行");
        }
    }

    private UserAccount register(String phone, UserRole role) {
        if (role == UserRole.CUSTOMER_SERVICE || role == UserRole.ADMIN) {
            throw new BusinessException("该角色不能自助注册");
        }

        UserAccount user = new UserAccount();
        user.setPhone(phone);
        user.setRole(role);
        user.setStatus(role == UserRole.PLAYER ? UserStatus.PENDING : UserStatus.ACTIVE);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        if (role == UserRole.PLAYER) {
            user.setOnlineStatus("offline");
        }
        return userAccountRepository.save(user);
    }
}
