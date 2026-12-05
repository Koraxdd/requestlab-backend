package com.koraxdd.requestlab.auth.dto;

public record RefreshResult(
        String accessToken,
        String refreshToken
) {
}
