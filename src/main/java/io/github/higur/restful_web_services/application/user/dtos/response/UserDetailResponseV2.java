package io.github.higur.restful_web_services.application.user.dtos.response;

import io.github.higur.restful_web_services.domain.user.enums.UserRole;

import java.time.LocalDate;

public record UserDetailResponseV2(Long id, String firstName, String lastName, String email, String phone, LocalDate birthDate, UserRole role, boolean active) {
}
