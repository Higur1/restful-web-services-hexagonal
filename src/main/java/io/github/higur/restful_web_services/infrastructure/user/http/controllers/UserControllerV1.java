package io.github.higur.restful_web_services.infrastructure.user.http.controllers;

import io.github.higur.restful_web_services.application.user.dtos.request.CreateUserRequestV1;
import io.github.higur.restful_web_services.application.user.dtos.request.UpdateUserRequestV1;
import io.github.higur.restful_web_services.application.user.dtos.response.UserDetailResponseV1;
import io.github.higur.restful_web_services.application.user.dtos.response.UserSummaryResponseV1;
import io.github.higur.restful_web_services.application.user.usecases.*;
import io.github.higur.restful_web_services.domain.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.infrastructure.user.http.assemblers.UserModelAssemblerV1;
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
@RequestMapping("/api/v1/users")
@Tag(name = "Users V1", description = "Endpoints for managing users - V1")
public class UserControllerV1 {

    private final CreateUser createUser;
    private final GetUserById getUserById;
    private final GetAllUsers getAllUsers;
    private final UpdateUser updateUser;
    private final DeactivateUser deactivateUser;
    private final ActivateUser activateUser;
    private final UserModelAssemblerV1 assemblerV1;

    public UserControllerV1(CreateUser createUser, GetUserById getUserById,
                            GetAllUsers getAllUsers, UpdateUser updateUser,
                            DeactivateUser deactivateUser, ActivateUser activateUser, UserModelAssemblerV1 assemblerV1) {
        this.createUser = createUser;
        this.getUserById = getUserById;
        this.getAllUsers = getAllUsers;
        this.updateUser = updateUser;
        this.deactivateUser = deactivateUser;
        this.activateUser = activateUser;
        this.assemblerV1 = assemblerV1;
    }

    @Operation(summary = "Create a new user")
    @PostMapping
    public ResponseEntity<EntityModel<UserDetailResponseV1>> create(@RequestBody CreateUserRequestV1 request) {
        var response = createUser.execute(request);
        var model = assemblerV1.toDetailModel(response);
        var location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(model);
    }

    @Operation(summary = "Get a user by ID")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<UserDetailResponseV1>> findById(@PathVariable Long id) {
        var user = getUserById.execute(id);
        return ResponseEntity.ok(assemblerV1.toDetailModel(user));
    }

    @Operation(summary = "Get all users with pagination")
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<UserSummaryResponseV1>>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageRequest = new PageRequest(page, size);
        var result = getAllUsers.execute(pageRequest);
        var models = result.getContent().stream()
                .map(assemblerV1::toSummaryModel)
                .toList();
        var collection = CollectionModel.of(models,
                linkTo(methodOn(UserControllerV1.class).findAll(page, size)).withSelfRel()
        );
        return ResponseEntity.ok(collection);
    }

    @Operation(summary = "Update a user")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<UserDetailResponseV1>> update(@PathVariable Long id, @RequestBody UpdateUserRequestV1 request) {
        var response = updateUser.execute(id, request);
        return ResponseEntity.ok(assemblerV1.toDetailModel(response));
    }

    @Operation(summary = "Deactivate a user")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        deactivateUser.execute(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Activate a user")
    @PatchMapping("/{id}/activate")
    public ResponseEntity<EntityModel<UserDetailResponseV1>> activate(@PathVariable Long id) {
        return ResponseEntity.ok(assemblerV1.toDetailModel(activateUser.execute(id)));
    }
}
