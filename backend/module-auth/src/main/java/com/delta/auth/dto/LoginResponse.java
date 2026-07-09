package com.delta.auth.dto;

public record LoginResponse(Long userId, String role, String token, String status) {
}
