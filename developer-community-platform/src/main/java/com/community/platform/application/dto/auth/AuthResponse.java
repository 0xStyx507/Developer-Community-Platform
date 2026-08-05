package com.community.platform.application.dto.auth;

public record AuthResponse(String accessToken, UserResponse user) {
}
