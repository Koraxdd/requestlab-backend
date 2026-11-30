package com.koraxdd.requestlab.auth.dto;

public record LoginResult(
        String accessToken,
        String refreshToken
) {
}
