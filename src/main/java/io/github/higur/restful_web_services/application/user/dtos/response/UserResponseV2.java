package io.github.higur.restful_web_services.application.user.dtos.response;

import com.fasterxml.jackson.annotation.JsonView;
import io.github.higur.restful_web_services.application.user.dtos.views.UserViews;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;

import java.time.LocalDate;

public record UserResponseV2(
        @JsonView(UserViews.List.class) Long id,
        @JsonView(UserViews.List.class) String firstName,
        @JsonView(UserViews.List.class) String lastName,
        @JsonView(UserViews.List.class) String email,
        @JsonView(UserViews.Detail.class) String phone,
        @JsonView(UserViews.Detail.class) LocalDate birthDate,
        @JsonView(UserViews.Detail.class) UserRole role,
        @JsonView(UserViews.List.class) boolean active
        ) {
}
