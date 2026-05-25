package io.github.higur.restful_web_services.application.user.dtos.request;

import java.time.LocalDate;

public record CreateUserRequest(String name, String email, LocalDate birthDate) {
}
