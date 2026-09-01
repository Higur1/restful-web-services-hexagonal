package io.github.higur.restful_web_services.infrastructure.shared.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BcryptPasswordHasherTest {

    private static final String RAW_PASSWORD = "raw-password";
    private static final String HASHED_PASSWORD = "hashed-password";

    @Mock
    private PasswordEncoder passwordEncoder;

    private BcryptPasswordHasher bcryptPasswordHasher;

    @BeforeEach
    void setUp() {
        bcryptPasswordHasher = new BcryptPasswordHasher(passwordEncoder);
    }

    @Test
    void givenRawPassword_whenHash_thenDelegatesToPasswordEncoderAndReturnsEncodedValue() {
        when(passwordEncoder.encode(RAW_PASSWORD)).thenReturn(HASHED_PASSWORD);

        var result = bcryptPasswordHasher.hash(RAW_PASSWORD);

        assertThat(result).isEqualTo(HASHED_PASSWORD);
        verify(passwordEncoder).encode(RAW_PASSWORD);
    }

    @Test
    void givenMatchingRawAndHashedPassword_whenMatches_thenReturnsTrue() {
        when(passwordEncoder.matches(RAW_PASSWORD, HASHED_PASSWORD)).thenReturn(true);

        var result = bcryptPasswordHasher.matches(RAW_PASSWORD, HASHED_PASSWORD);

        assertThat(result).isTrue();
        verify(passwordEncoder).matches(RAW_PASSWORD, HASHED_PASSWORD);
    }

    @Test
    void givenNonMatchingRawAndHashedPassword_whenMatches_thenReturnsFalse() {
        when(passwordEncoder.matches(RAW_PASSWORD, HASHED_PASSWORD)).thenReturn(false);

        var result = bcryptPasswordHasher.matches(RAW_PASSWORD, HASHED_PASSWORD);

        assertThat(result).isFalse();
        verify(passwordEncoder).matches(RAW_PASSWORD, HASHED_PASSWORD);
    }
}
