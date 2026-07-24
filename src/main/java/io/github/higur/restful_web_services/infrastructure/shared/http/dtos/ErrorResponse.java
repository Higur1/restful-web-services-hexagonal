package io.github.higur.restful_web_services.infrastructure.shared.http.dtos;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorResponse(int status, String message, LocalDateTime timestamp, List<FieldErrorResponse> errors) {
    public static ErrorResponse of(int status, String message) {
        return new ErrorResponse(status, message, LocalDateTime.now(), null);
    }

    public static ErrorResponse ofValidation(int status, String message, List<FieldErrorResponse> errors) {
        return new ErrorResponse(status, message, LocalDateTime.now(), errors);
    }
}
