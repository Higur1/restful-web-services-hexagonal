package io.github.higur.restful_web_services.infrastructure.shared.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

public class JwtTokenServiceTest {

    private static final String EMAIL = "john@email.com";
    private static final String ROLE = "USER";

    private JwtTokenService tokenService;
    private String token;

    @BeforeEach
    void setUp() {
        tokenService = buildTokenService("test-secret-key-with-at-least-256-bits-long");
        token = tokenService.generateToken(EMAIL, ROLE);
    }

    @Test
    void givenEmailAndRole_whenGenerateToken_thenReturnsNonBlankToken() {
        assertThat(token).isNotBlank();
    }

    @Test
    void givenGeneratedToken_whenExtractRole_thenReturnsOriginalEmail() {
        assertThat(tokenService.extractEmail(token)).isEqualTo(EMAIL);
    }

    @Test
    void givenGeneratedToken_whenExtractRole_thenReturnsOriginalRole() {
        assertThat(tokenService.extractRole(token)).isEqualTo(ROLE);
    }

    @Test
    void givenGeneratedToken_whenIsTokenValid_thenReturnsTrue() {
        assertThat(tokenService.isTokenValid(token)).isTrue();
    }

    @Test
    void givenMalformedToken_whenIsTokenValid_thenReturnFalse() {
        assertThat(tokenService.isTokenValid("not-a-valid-jwt")).isFalse();
    }

    @Test
    void givenTokenSignedWithDifferentKey_whenIsTokenValid_thenReturnsFalse() {
        var otherService = buildTokenService("another-secret-key-with-256-bits-minimum");
        var otherToken = otherService.generateToken(EMAIL, ROLE);

        assertThat(tokenService.isTokenValid(otherToken)).isFalse();
    }

    private JwtTokenService buildTokenService(String rawSecret) {
        var service = new JwtTokenService();
        var secret = Base64.getEncoder().encodeToString(rawSecret.getBytes());
        ReflectionTestUtils.setField(service, "secret", secret);
        ReflectionTestUtils.setField(service, "expiration", 3600000L);
        return service;
    }
}
