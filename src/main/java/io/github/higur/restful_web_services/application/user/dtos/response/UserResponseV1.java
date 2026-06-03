package io.github.higur.restful_web_services.application.user.dtos.response;

import com.fasterxml.jackson.annotation.JsonFilter;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;

import java.time.LocalDate;

@JsonFilter("userFilter")
public record UserResponseV1(Long id, String name, String email, String phone, LocalDate birthDate, UserRole role, boolean active) {
}
