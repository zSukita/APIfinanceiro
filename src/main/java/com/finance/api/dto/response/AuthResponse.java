package com.finance.api.dto.response;

import com.finance.api.entity.User;
import java.util.UUID;

public record AuthResponse(
    String accessToken,
    String refreshToken,
    String tokenType,
    Long expiresIn,
    UserResponse user
) {
    public static AuthResponse of(String accessToken, String refreshToken, Long expiresIn, User user) {
        return new AuthResponse(
            accessToken,
            refreshToken,
            "Bearer",
            expiresIn,
            UserResponse.from(user)
        );
    }
}