package io.github.higur.restful_web_services.infrastructure.user.http.mappers;

import io.github.higur.restful_web_services.application.user.dtos.request.CreateUserRequestV1;
import io.github.higur.restful_web_services.application.user.dtos.request.CreateUserRequestV2;
import io.github.higur.restful_web_services.application.user.dtos.request.UpdateUserRequestV1;
import io.github.higur.restful_web_services.application.user.dtos.request.UpdateUserRequestV2;
import io.github.higur.restful_web_services.application.user.dtos.response.*;

public class UserMapperV2 {

    public static UserDetailResponseV2 toDetailResponse(UserDetailResponseV1 user){
        var names = splitName(user.name());
        return new UserDetailResponseV2(
                user.id(),
                names[0],
                names[1],
                user.email(),
                user.phone(),
                user.birthDate(),
                user.role(),
                user.active()
        );
    }

    public static UserSummaryResponseV2 toSummaryResponse(UserSummaryResponseV1 user){
        var names = splitName(user.name());
        return new UserSummaryResponseV2(user.id(), names[0], names[1], user.email(), user.role(), user.active());
    }

    public static CreateUserRequestV1 toV1Request(CreateUserRequestV2 request){
        var name = request.firstName() + " " + request.lastName();
        return new CreateUserRequestV1(
                name,
                request.email(),
                request.password(),
                request.phone(),
                request.birthDate());
    }

    public static UpdateUserRequestV1 toV1Request(UpdateUserRequestV2 request){
        var name = request.firstName() + " " + request.lastName();
        return new UpdateUserRequestV1(
                name,
                request.email(),
                request.phone(),
                request.birthDate()
        );
    }

    private static String[] splitName(String name){
        var parts = name.split(" ", 2);
        return new String[]{parts[0], parts.length > 1 ? parts[1] : ""};
    }
}
