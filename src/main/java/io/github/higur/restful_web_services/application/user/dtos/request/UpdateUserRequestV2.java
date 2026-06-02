package io.github.higur.restful_web_services.application.user.dtos.request;

import java.time.LocalDate;

public record UpdateUserRequestV2(String firstName, String lastName, String email, String phone, LocalDate birthDate) {
}
