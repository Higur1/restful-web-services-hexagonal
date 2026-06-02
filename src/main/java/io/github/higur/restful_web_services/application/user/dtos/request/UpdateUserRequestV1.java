package io.github.higur.restful_web_services.application.user.dtos.request;

import java.time.LocalDate;

public record UpdateUserRequestV1(String name, String email, String phone, LocalDate birthDate) {
}
