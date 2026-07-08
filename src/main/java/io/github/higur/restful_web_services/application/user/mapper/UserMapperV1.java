package io.github.higur.restful_web_services.application.user.mapper;

import io.github.higur.restful_web_services.application.user.dtos.response.UserDetailResponseV1;
import io.github.higur.restful_web_services.application.user.dtos.response.UserSummaryResponseV1;
import io.github.higur.restful_web_services.domain.user.entities.User;

public class UserMapperV1 {
    public static UserDetailResponseV1 toDetailResponse(User user){
        return new UserDetailResponseV1(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getBirthDate(),
                user.getRole(),
                user.isActive()
        );
    }

    public static UserSummaryResponseV1 toSummaryResponse(User user){
        return new UserSummaryResponseV1(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isActive()
        );
    }
}
