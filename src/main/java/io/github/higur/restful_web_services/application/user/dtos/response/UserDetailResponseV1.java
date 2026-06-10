package io.github.higur.restful_web_services.application.user.dtos.response;

import io.github.higur.restful_web_services.domain.user.enums.UserRole;

import java.time.LocalDate;

public record UserDetailResponseV1(Long id, String name, String email, String phone, LocalDate birthDate, UserRole role, boolean active) {
}
