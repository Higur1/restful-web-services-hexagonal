package io.github.higur.restful_web_services.infrastructure.shared.http.handlers;

import io.github.higur.restful_web_services.domain.shared.exceptions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
public class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void givenResourceNotFoundException_whenHandle_thenReturns404WithExceptionMessage() {
        var response = handler.handleResourceNotFoundException(new ResourceNotFoundException("Post not found"));

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody().status()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(response.getBody().message()).isEqualTo("Post not found");
    }

    @Test
    void givenForbiddenException_whenHandle_thenReturns403WithExceptionMessage() {
        var response = handler.handleForbiddenException(new ForbiddenException("You cannot deactivate this post"));

        assertThat(response.getStatusCode().value()).isEqualTo(403);
        assertThat(response.getBody().status()).isEqualTo(HttpStatus.FORBIDDEN.value());
        assertThat(response.getBody().message()).isEqualTo("You cannot deactivate this post");
    }

    @Test
    void givenValidationException_whenHandle_thenReturns400WithFieldViolationMapped() {
        var violations = List.of(new FieldViolation("Name", "Name is required"));
        var response = handler.handleValidationException(new ValidationException("Invalid request", violations));

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody().message()).isEqualTo("Invalid request");
        assertThat(response.getBody().errors()).hasSize(1);
        assertThat(response.getBody().errors().get(0).field()).isEqualTo("Name");
        assertThat(response.getBody().errors().get(0).message()).isEqualTo("Name is required");
    }

    @Test
    void givenDomainException_whenHandle_thenReturns400WithExceptionMessage() {
        var response = handler.handleDomainException(new DomainException("Something went wrong"));

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody().message()).isEqualTo("Something went wrong");
    }

    @Test
    void givenHttpMessageNotReadableException_whenHandle_thenReturns400WithGenericMessage() {
        var response = handler.handleHttpMessageNotReadableException(mock(HttpMessageNotReadableException.class));

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody().message()).isEqualTo("Malformed request body");
    }

    @Test
    void givenNoResourceFoundException_whenHandle_thenReturns404WithGenericMessage() {
        var response = handler.handleNoResourceFoundException(mock(NoResourceFoundException.class));

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody().message()).isEqualTo("Resource not found");
    }

    @Test
    void givenHttpRequestMethodNotSupportedException_whenHandle_thenReturns405WithGenericMessage() {
        var response = handler.handleHttpRequestMethodNotSupportedException(new HttpRequestMethodNotSupportedException("PATCH"));

        assertThat(response.getStatusCode().value()).isEqualTo(405);
        assertThat(response.getBody().message()).isEqualTo("Method not allowed");
    }

    @Test
    void givenAuthenticationException_whenHandle_thenReturns401WithGenericMessage() {
        var response = handler.handleAuthenticationException(new BadCredentialsException("Bad credentials"));

        assertThat(response.getStatusCode().value()).isEqualTo(401);
        assertThat(response.getBody().message()).isEqualTo("Invalid credentials");
    }

    @Test
    void givenGenericException_whenHandle_thenReturns500WithGenericMessage() {
        var response = handler.handleGenericException(new Exception("unexpected"));

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody().message()).isEqualTo("Internal server error");
    }
}
