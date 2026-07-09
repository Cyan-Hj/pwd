package com.delta.common.security;

public record LoginUser(Long userId, String role, Integer tokenVersion) {
}
