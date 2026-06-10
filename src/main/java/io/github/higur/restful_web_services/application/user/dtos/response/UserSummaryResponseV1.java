package io.github.higur.restful_web_services.application.user.dtos.response;

import io.github.higur.restful_web_services.domain.user.enums.UserRole;

public record UserSummaryResponseV1(Long id, String name, String email, UserRole role, boolean active) {
}
