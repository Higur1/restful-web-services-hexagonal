package io.github.higur.restful_web_services.infrastructure.user.http.assemblers;

import io.github.higur.restful_web_services.application.user.dtos.response.UserDetailResponseV2;
import io.github.higur.restful_web_services.application.user.dtos.response.UserSummaryResponseV2;
import io.github.higur.restful_web_services.infrastructure.user.http.controllers.UserControllerV2;
import org.jspecify.annotations.NonNull;
import org.springframework.hateoas.EntityModel;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class UserModelAssemblerV2 {

    public EntityModel<UserDetailResponseV2> toDetailModel(@NonNull UserDetailResponseV2 user) {
        return EntityModel.of(user,
                linkTo(methodOn(UserControllerV2.class).findById(user.id())).withSelfRel(),
                linkTo(methodOn(UserControllerV2.class).findAll(0, 10)).withRel("all-users"),
                linkTo(methodOn(UserControllerV2.class).deactivate(user.id())).withRel("deactivate"),
                linkTo(methodOn(UserControllerV2.class).activate(user.id())).withRel("activate")
        );
    }

    public EntityModel<UserSummaryResponseV2> toSummaryModel(@NonNull UserSummaryResponseV2 user){
        return EntityModel.of(user,
                linkTo(methodOn(UserControllerV2.class).findById(user.id())).withSelfRel(),
                linkTo(methodOn(UserControllerV2.class).findAll(0, 10)).withRel("all-users")
                );
    }
}
