package com.delta.system.util;

import com.delta.common.exception.BusinessException;

/** 账号手机号规范化：去掉用户复制粘贴时常见的空白/不可见字符，并校验为中国大陆手机号。 */
public final class PhoneNormalizer {

    private PhoneNormalizer() {}

    public static String normalize(String phone) {
        if (phone == null) {
            throw new BusinessException("手机号不能为空");
        }
        String normalized = phone
                .replaceAll("[\\s\\u00A0\\u1680\\u180E\\u2000-\\u200D\\u2028\\u2029\\u202F\\u205F\\u2060\\u3000\\uFEFF]+", "")
                .trim();
        if (normalized.isBlank()) {
            throw new BusinessException("手机号不能为空");
        }
        if (!normalized.matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException("手机号格式不正确");
        }
        return normalized;
    }
}
