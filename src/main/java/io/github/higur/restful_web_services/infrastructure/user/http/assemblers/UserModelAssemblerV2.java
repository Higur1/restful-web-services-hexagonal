package io.github.higur.restful_web_services.infrastructure.user.http.assemblers;

import io.github.higur.restful_web_services.application.user.dtos.response.UserResponseV2;
import io.github.higur.restful_web_services.infrastructure.user.http.controllers.UserControllerV1;
import io.github.higur.restful_web_services.infrastructure.user.http.controllers.UserControllerV2;
import org.jspecify.annotations.NonNull;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import org.springframework.stereotype.Component;

@Component
public class UserModelAssemblerV2 implements RepresentationModelAssembler<UserResponseV2, EntityModel<UserResponseV2>> {
    @Override
    public EntityModel<UserResponseV2> toModel(@NonNull UserResponseV2 user) {
        return EntityModel.of(user,
                linkTo(methodOn(UserControllerV2.class).findById(user.id())).withSelfRel(),
                linkTo(methodOn(UserControllerV2.class).findAll(0, 10)).withRel("all-users"),
                linkTo(methodOn(UserControllerV2.class).deactivate(user.id())).withRel("deactivate"),
                linkTo(methodOn(UserControllerV2.class).activate(user.id())).withRel("activate")
        );
    }
}
