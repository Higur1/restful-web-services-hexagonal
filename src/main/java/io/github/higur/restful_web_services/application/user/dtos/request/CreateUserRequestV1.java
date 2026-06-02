package io.github.higur.restful_web_services.application.user.dtos.request;

import java.time.LocalDate;

public record CreateUserRequestV1(String name, String email, String password, String phone, LocalDate birthDate) {
}
