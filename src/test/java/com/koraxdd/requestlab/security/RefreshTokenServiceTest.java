package com.koraxdd.requestlab.security;

import com.koraxdd.requestlab.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RefreshTokenServiceTest {
    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @InjectMocks
    private RefreshTokenService refreshTokenService;

    @Test
    void generateToken_generates32ByteToken() {
        String token = refreshTokenService.generateToken();

        assertThat(token.matches("^[A-Za-z0-9_-]{43}$"));

        byte[] decoded = Base64.getUrlDecoder().decode(token);

        assertThat(decoded.length).isEqualTo(32);
    }

    @Test
    void hashToken_hashingSameTokensReturnsSameOutput() {
        String token = "abc";

        String hash1 = refreshTokenService.hashToken(token);
        String hash2 = refreshTokenService.hashToken(token);

        assertThat(hash1).isEqualTo(hash2);
    }

    @Test
    void hashToken_hashingDifferentTokensReturnsDifferentOutputs() {
        String token1 = "abc";
        String token2 = "def";

        String hash1 = refreshTokenService.hashToken(token1);
        String hash2 = refreshTokenService.hashToken(token2);

        assertThat(hash1).isNotEqualTo(hash2);
    }

    @Test
    void createRefreshToken_savesRefreshToken() {
        User user = new User("Test", "test@test.com", "testhash");
        String rawToken = refreshTokenService.createRefreshToken(user);

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(captor.capture());
        RefreshToken refreshToken = captor.getValue();

        assertThat(refreshToken.getTokenHash()).isEqualTo(refreshTokenService.hashToken(rawToken));
    }

    @Test
    void verifyRefreshToken_throwsResponseStatusExceptionIfRefreshTokenNotFound() {
        when(refreshTokenRepository.findByTokenHash(anyString())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> refreshTokenService
                .verifyRefreshToken("abc"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("No valid refresh token");
    }

    @Test
    void verifyRefreshToken_throwsResponseStatusExceptionIfRefreshTokenRevoked() {
        User user = new User("Test", "test@test.com", "testhash");
        RefreshToken token = new RefreshToken(user, "hash", Instant.now().plusSeconds(300));
        token.revoke();

        when(refreshTokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(token));

        assertThatThrownBy(() -> refreshTokenService
                .verifyRefreshToken("abc"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Refresh token has been revoked");
    }

    @Test
    void verifyRefreshToken_throwsResponseStatusExceptionIfRefreshTokenExpired() {
        User user = new User("Test", "test@test.com", "testhash");
        RefreshToken token = new RefreshToken(user, "hash", Instant.now().minusSeconds(300));

        when(refreshTokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(token));

        assertThatThrownBy(() -> refreshTokenService
                .verifyRefreshToken("abc"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Refresh token has expired");
    }

    @Test
    void verifyRefreshToken_validRefreshTokenReturnsToken() {
        User user = new User("Test", "test@test.com", "testhash");
        RefreshToken token = new RefreshToken(user, "hash", Instant.now().plusSeconds(300));

        when(refreshTokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(token));

        assertThat(refreshTokenService.verifyRefreshToken("abc")).isSameAs(token);
    }

    @Test
    void revokeRefreshToken_revokesRefreshTokenAndSaves() {
        User user = new User("Test", "test@test.com", "testhash");
        RefreshToken refreshToken = new RefreshToken(user, "hash", Instant.now().plusSeconds(300));

        refreshTokenService.revokeRefreshToken(refreshToken);

        assertThat(refreshToken.isRevoked()).isTrue();
        verify(refreshTokenRepository).save(refreshToken);
    }

    @Test
    void revokeIfActive_revokesRefreshTokenIfActive() {
        User user = new User("Test", "test@test.com", "testhash");
        RefreshToken refreshToken = new RefreshToken(user, "hash", Instant.now().plusSeconds(300));

        when(refreshTokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(refreshToken));
        refreshTokenService.revokeIfActive("abc");

        assertThat(refreshToken.isRevoked()).isTrue();
        verify(refreshTokenRepository).save(refreshToken);
    }

    @Test
    void revokeIfActive_doesNothingIfRefreshTokenAlreadyRevoked() {
        User user = new User("Test", "test@test.com", "testhash");
        RefreshToken refreshToken = new RefreshToken(user, "hash", Instant.now().plusSeconds(300));
        refreshToken.revoke();

        when(refreshTokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(refreshToken));
        refreshTokenService.revokeIfActive("abc");

        verify(refreshTokenRepository, never()).save(any());
    }
}
