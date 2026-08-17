package io.github.higur.restful_web_services.infrastructure.shared.http.controller;

import io.github.higur.restful_web_services.application.auth.dtos.request.LoginRequest;
import io.github.higur.restful_web_services.application.auth.dtos.response.LoginResponse;
import io.github.higur.restful_web_services.application.auth.usecases.Login;
import io.github.higur.restful_web_services.domain.shared.security.TokenService;
import io.github.higur.restful_web_services.infrastructure.shared.http.handlers.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest(AuthController.class)
@Import(GlobalExceptionHandler.class)
public class AuthControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private Login login;

    @MockitoBean
    private TokenService tokenService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void shouldLoginAndReturn200WithTokenAndRole() {
        when(login.execute(any(LoginRequest.class)))
                .thenReturn(new LoginResponse("generated-token", "USER"));

        assertThat(mvc.post().uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "john@example.com",
                            "password": "raw-password"
                        }
                        """))
                .hasStatus(200)
                .bodyJson()
                .hasPathSatisfying("$.token", token -> assertThat(token).isEqualTo("generated-token"))
                .hasPathSatisfying("$.role", role -> assertThat(role).isEqualTo("USER"));
    }

    @Test
    void shouldReturn400WhenRequestBodyIsMalformed() {
        assertThat(mvc.post().uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ invalid-json"))
                .hasStatus(400);
    }

    @Test
    void shouldReturn401WhenCredentialsAreInvalid() {
        when(login.execute(any(LoginRequest.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        assertThat(mvc.post().uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "john@example.com",
                            "password": "wrong-password"
                        }
                        """))
                .hasStatus(401);
    }
}
