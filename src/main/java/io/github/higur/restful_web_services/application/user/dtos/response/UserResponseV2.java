package io.github.higur.restful_web_services.application.user.dtos.response;

import java.time.LocalDate;

public record UserResponseV2(Long id, String firstName, String lastName, String email, LocalDate birthDate) {
}
