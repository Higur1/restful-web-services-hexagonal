package io.github.higur.restful_web_services.application.user.dtos.request;

import java.time.LocalDate;

public record CreateUserRequestV2(String firstName, String lastName, String email, String password, String phone, LocalDate birthDate) {
}
