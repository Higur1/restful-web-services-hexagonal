package io.github.higur.restful_web_services.infrastructure.shared.security;

import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SpringAuthenticationServiceTest {

    private static final String EMAIL = "john@email.com";
    private static final String PASSWORD = "raw-password";

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private Authentication authentication;

    private SpringAuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        authenticationService = new SpringAuthenticationService(authenticationManager);
    }

    @Test
    void givenValidCredentials_whenAuthenticate_thenDelegatesToAuthenticationManagerWithEmailAndPassword() {
        var user = UserTestBuilder.aUser().build();
        when(authentication.getPrincipal()).thenReturn(new AuthenticateUser(user));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        authenticationService.authenticate(EMAIL, PASSWORD);

        var captor = ArgumentCaptor.forClass(UsernamePasswordAuthenticationToken.class);
        verify(authenticationManager).authenticate(captor.capture());
        assertThat(captor.getValue().getPrincipal()).isEqualTo(EMAIL);
        assertThat(captor.getValue().getCredentials()).isEqualTo(PASSWORD);
    }

    @Test
    void givenAuthenticationManagerReturnsAuthenticateUserPrincipal_whenAuthenticate_thenReturnsWrappedUser() {
        var user = UserTestBuilder.aUser().withEmail(EMAIL).build();
        when(authentication.getPrincipal()).thenReturn(new AuthenticateUser(user));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        var result = authenticationService.authenticate(EMAIL, PASSWORD);

        assertThat(result).isEqualTo(user);
    }

    @Test
    void givenInvalidCredentials_whenAuthenticate_thenPropagatesAuthenticationManagerException() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("bad credentials"));

        assertThatExceptionOfType(BadCredentialsException.class)
                .isThrownBy(() -> authenticationService.authenticate(EMAIL, PASSWORD));
    }
}
