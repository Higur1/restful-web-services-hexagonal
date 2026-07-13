package io.github.higur.restful_web_services.infrastructure.post.http.assemblers;

import io.github.higur.restful_web_services.application.post.dtos.response.PostDetailResponseV1;
import io.github.higur.restful_web_services.application.post.dtos.response.PostSummaryResponseV1;
import io.github.higur.restful_web_services.infrastructure.post.http.controllers.PostControllerV1;
import org.jspecify.annotations.NonNull;
import org.springframework.hateoas.EntityModel;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

public class PostModelAssemblerV1 {
    public EntityModel<PostDetailResponseV1> toDetailModel(@NonNull PostDetailResponseV1 post) {
        return EntityModel.of(post,
                linkTo(methodOn(PostControllerV1.class).findById(post.id())).withSelfRel(),
                linkTo(methodOn(PostControllerV1.class).getFeed(0, 10)).withRel("feed"),
                linkTo(methodOn(PostControllerV1.class).deactivate(post.id(), null)).withRel("deactivate")
        );
    }

    public EntityModel<PostSummaryResponseV1> toSummaryModel(PostSummaryResponseV1 post) {
        return EntityModel.of(post,
                linkTo(methodOn(PostControllerV1.class).findById(post.id())).withSelfRel(),
                linkTo(methodOn(PostControllerV1.class).getFeed(0, 10)).withRel("feed")
        );
    }
}
