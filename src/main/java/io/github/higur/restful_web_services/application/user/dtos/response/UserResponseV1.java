package io.github.higur.restful_web_services.application.user.dtos.response;

import java.time.LocalDate;

public record UserResponseV1(Long id, String name, String email, LocalDate birthDate) {
}
