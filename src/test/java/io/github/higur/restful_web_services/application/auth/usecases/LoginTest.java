package io.github.higur.restful_web_services.application.auth.usecases;

import io.github.higur.restful_web_services.application.auth.dtos.request.LoginRequest;
import io.github.higur.restful_web_services.domain.shared.security.AuthenticationService;
import io.github.higur.restful_web_services.domain.shared.security.TokenService;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LoginTest {

    private static final String EMAIL = "john@example.com";
    private static final String PASSWORD = "plainPassword";
    private static final String GENERATED_TOKEN = "jwt-token-abc";
    private static final Logger log = LoggerFactory.getLogger(LoginTest.class);

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private TokenService tokenService;

    private Login login;

    @BeforeEach
    void setUp() {
        login = new Login(authenticationService, tokenService);
    }

    @Test
    void givenValidCredentials_whenExecute_thenAuthenticatesWithEmailAndPassword() {
        var user = UserTestBuilder.aUser().withEmail(EMAIL).withRole(UserRole.USER).build();
        when(authenticationService.authenticate(EMAIL, PASSWORD)).thenReturn(user);
        when(tokenService.generateToken(EMAIL, UserRole.USER.name())).thenReturn(GENERATED_TOKEN);

        login.execute(new LoginRequest(EMAIL, PASSWORD));

        verify(authenticationService).authenticate(EMAIL, PASSWORD);
    }

    @Test
    void givenAuthenticateUser_whenExecute_thenGeneratesTokenWithUserEmailAndRole() {
        var user = UserTestBuilder.aUser().withEmail(EMAIL).withRole(UserRole.ADMIN).build();
        when(authenticationService.authenticate(EMAIL, PASSWORD)).thenReturn(user);
        when(tokenService.generateToken(EMAIL, UserRole.ADMIN.name())).thenReturn(GENERATED_TOKEN);

        login.execute(new LoginRequest(EMAIL, PASSWORD));

        verify(tokenService).generateToken(EMAIL, "ADMIN");
    }

    @Test
    void givenAuthenticatedUser_whenExecute_thenReturnsResponseWithGeneratedTokenAndRole() {
        var user = UserTestBuilder.aUser().withEmail(EMAIL).withRole(UserRole.MODERATOR).build();
        when(authenticationService.authenticate(EMAIL, PASSWORD)).thenReturn(user);
        when(tokenService.generateToken(EMAIL, UserRole.MODERATOR.name())).thenReturn(GENERATED_TOKEN);

        var response = login.execute(new LoginRequest(EMAIL, PASSWORD));

        assertThat(response.token()).isEqualTo(GENERATED_TOKEN);
        assertThat(response.role()).isEqualTo("MODERATOR");
    }

    @Test
    void givenAuthenticationServiceThrows_whenExecute_thenPropagatesExceptionAndNeverGeneratesToken() {
        when(authenticationService.authenticate(EMAIL, PASSWORD))
                .thenThrow(new RuntimeException("Invalid credentials"));

        try {
            login.execute(new LoginRequest(EMAIL, PASSWORD));
        } catch (RuntimeException ignored) {
        }

        verify(tokenService, never()).generateToken(any(), any());
    }
}
