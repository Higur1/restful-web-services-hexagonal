package io.github.higur.restful_web_services.infrastructure.user.http.controllers;

import com.fasterxml.jackson.annotation.JsonView;
import io.github.higur.restful_web_services.application.user.dtos.request.CreateUserRequestV2;
import io.github.higur.restful_web_services.application.user.dtos.request.UpdateUserRequestV2;
import io.github.higur.restful_web_services.application.user.dtos.response.UserResponseV2;
import io.github.higur.restful_web_services.application.user.dtos.views.UserViews;
import io.github.higur.restful_web_services.application.user.usecases.*;
import io.github.higur.restful_web_services.domain.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.infrastructure.user.http.assemblers.UserModelAssemblerV2;
import io.github.higur.restful_web_services.infrastructure.user.http.mappers.UserMapperV2;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v2/users")
@Tag(name = "Users V2", description = "Endpoints for managing users - V2")
public class UserControllerV2 {

    private final CreateUser createUser;
    private final GetUserById getUserById;
    private final GetAllUsers getAllUsers;
    private final UpdateUser updateUser;
    private final DeactivateUser deactivateUser;
    private final ActivateUser activateUser;
    private final UserModelAssemblerV2 assemblerV2;

    public UserControllerV2(CreateUser createUser, GetUserById getUserById,
                            GetAllUsers getAllUsers, UpdateUser updateUser,
                            DeactivateUser deactivateUser, ActivateUser activateUser,
                            UserModelAssemblerV2 assemblerV2) {
        this.createUser = createUser;
        this.getUserById = getUserById;
        this.getAllUsers = getAllUsers;
        this.updateUser = updateUser;
        this.deactivateUser = deactivateUser;
        this.activateUser = activateUser;
        this.assemblerV2 = assemblerV2;
    }

    @Operation(summary = "Create a new user")
    @JsonView(UserViews.Detail.class)
    @PostMapping
    public ResponseEntity<EntityModel<UserResponseV2>> create(@RequestBody CreateUserRequestV2 request) {
        var response = createUser.execute(UserMapperV2.toV1Request(request));
        var model = assemblerV2.toModel(UserMapperV2.toResponse(response));
        var location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(model);
    }

    @Operation(summary = "Get a user by ID")
    @JsonView(UserViews.Detail.class)
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<UserResponseV2>> findById(@PathVariable Long id) {
        var user = getUserById.execute(id);
        return ResponseEntity.ok(assemblerV2.toModel(UserMapperV2.toResponse(user)));
    }

    @Operation(summary = "Get all users with pagination")
    @JsonView(UserViews.List.class)
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<UserResponseV2>>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageRequest = new PageRequest(page, size);
        var result = getAllUsers.execute(pageRequest);
        var model = result.getContent().stream()
                .map(user -> assemblerV2.toModel(UserMapperV2.toResponse(user)))
                .toList();
        var collection = CollectionModel.of(model,
                linkTo(methodOn(UserControllerV2.class).findAll(page, size)).withSelfRel()
        );
        return ResponseEntity.ok(collection);
    }

    @Operation(summary = "Update a user")
    @JsonView(UserViews.Detail.class)
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<UserResponseV2>> update(@PathVariable Long id, @RequestBody UpdateUserRequestV2 request) {
        var response = updateUser.execute(id, UserMapperV2.toV1Request(request));
        return ResponseEntity.ok(assemblerV2.toModel(UserMapperV2.toResponse(response)));
    }

    @Operation(summary = "Deactivate a user")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        deactivateUser.execute(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Activate a user")
    @JsonView(UserViews.Detail.class)
    @PatchMapping("/{id}/activate")
    public ResponseEntity<EntityModel<UserResponseV2>> activate(@PathVariable Long id){
        return ResponseEntity.ok(assemblerV2.toModel(UserMapperV2.toResponse(activateUser.execute(id))));
    }
}
