package io.github.higur.restful_web_services.infrastructure.user.http.assemblers;

import io.github.higur.restful_web_services.application.user.dtos.response.UserDetailResponseV1;
import io.github.higur.restful_web_services.application.user.dtos.response.UserSummaryResponseV1;
import io.github.higur.restful_web_services.infrastructure.user.http.controllers.UserControllerV1;
import org.jspecify.annotations.NonNull;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;
import org.springframework.stereotype.Component;

@Component
public class UserModelAssemblerV1{

    public EntityModel<UserDetailResponseV1> toDetailModel(@NonNull UserDetailResponseV1 user) {
        return EntityModel.of(user,
                linkTo(methodOn(UserControllerV1.class).findById(user.id())).withSelfRel(),
                linkTo(methodOn(UserControllerV1.class).findAll(0, 10)).withRel("all-users"),
                linkTo(methodOn(UserControllerV1.class).deactivate(user.id())).withRel("deactivate"),
                linkTo(methodOn(UserControllerV1.class).activate(user.id())).withRel("activate")
        );
    }

    public EntityModel<UserSummaryResponseV1> toSummaryModel(@NonNull UserSummaryResponseV1 user){
        return EntityModel.of(user,
                linkTo(methodOn(UserControllerV1.class).findById(user.id())).withSelfRel(),
                linkTo(methodOn(UserControllerV1.class).findAll(0, 10)).withRel("all-users"));
    }
}
