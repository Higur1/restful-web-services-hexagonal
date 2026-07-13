package io.github.higur.restful_web_services.infrastructure.post.http.controllers;

import io.github.higur.restful_web_services.application.post.dtos.request.CreatePostRequestV1;
import io.github.higur.restful_web_services.application.post.dtos.response.PostDetailResponseV1;
import io.github.higur.restful_web_services.application.post.dtos.response.PostSummaryResponseV1;
import io.github.higur.restful_web_services.application.post.usecases.*;
import io.github.higur.restful_web_services.domain.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.infrastructure.post.http.assemblers.PostModelAssemblerV1;
import io.github.higur.restful_web_services.infrastructure.shared.security.AuthenticateUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/v1/posts")
@Tag(name = "Posts V1", description = "Endpoints for managing posts")
public class PostControllerV1 {

    private final CreatePost createPost;
    private final ActivatePost activatePost;
    private final DeactivatePost deactivatePost;
    private final GetFeed getFeed;
    private final GetPostById getPostById;
    private final GetPostsByUser getPostsByUser;
    private final PostModelAssemblerV1 assemblerV1;

    public PostControllerV1(
            CreatePost createPost,
            ActivatePost activatePost,
            DeactivatePost deactivatePost,
            GetFeed getFeed,
            GetPostById getPostById,
            GetPostsByUser getPostsByUser,
            PostModelAssemblerV1 assemblerV1
    ) {
        this.createPost = createPost;
        this.activatePost = activatePost;
        this.deactivatePost = deactivatePost;
        this.getFeed = getFeed;
        this.getPostById = getPostById;
        this.getPostsByUser = getPostsByUser;
        this.assemblerV1 = assemblerV1;
    }

    @Operation(summary = "Create a post")
    @PostMapping
    public ResponseEntity<EntityModel<PostDetailResponseV1>> create(
            @RequestBody CreatePostRequestV1 requestV1,
            Authentication authentication
    ) {
        var requesterId = extractUserId(authentication);
        var response = createPost.execute(requesterId, requestV1);
        var model = assemblerV1.toDetailModel(response);
        var location = ServletUriComponentsBuilder
                .fromCurrentRequest().path("/{id}")
                .buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(model);
    }

    @Operation(summary = "Activate a post")
    @PatchMapping("/{id}/activate")
    public ResponseEntity<Void> activate(
            @PathVariable Long id,
            Authentication authentication
    ) {
        var requesterId = extractUserId(authentication);
        var canActivateAnyPost = hasRole(authentication);
        activatePost.execute(id, requesterId, canActivateAnyPost);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Deactivate a post")
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivate(
            @PathVariable Long id, Authentication authentication
    ) {
        var requesterId = extractUserId(authentication);
        var canDeactivateAnyPost = hasRole(authentication);
        deactivatePost.execute(id, requesterId, canDeactivateAnyPost);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get a post by ID")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<PostDetailResponseV1>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(assemblerV1.toDetailModel(getPostById.execute(id)));
    }

    @Operation(summary = "Get feed")
    @GetMapping
    public ResponseEntity<List<EntityModel<PostSummaryResponseV1>>> getFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        var result = getFeed.execute(new PageRequest(page, size));
        var models = result.getContent().stream().map(assemblerV1::toSummaryModel).toList();
        return ResponseEntity.ok(models);
    }

    @Operation(summary = "Get posts by user")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<EntityModel<PostSummaryResponseV1>>> getByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        var result = getPostsByUser.execute(userId, new PageRequest(page, size));
        var models = result.getContent().stream().map(assemblerV1::toSummaryModel).toList();
        return ResponseEntity.ok(models);
    }

    private Long extractUserId(Authentication authentication) {
        return ((AuthenticateUser) authentication.getPrincipal()).getUser().getId();
    }

    private boolean hasRole(Authentication authentication) {
        return authentication.getAuthorities().stream().anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
    }

}
