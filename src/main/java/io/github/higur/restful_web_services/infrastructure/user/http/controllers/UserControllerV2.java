package io.github.higur.restful_web_services.infrastructure.user.http.controllers;

import io.github.higur.restful_web_services.application.user.dtos.request.CreateUserRequestV2;
import io.github.higur.restful_web_services.application.user.dtos.request.UpdateUserRequestV2;
import io.github.higur.restful_web_services.application.user.dtos.response.UserResponseV2;
import io.github.higur.restful_web_services.application.user.usecases.*;
import io.github.higur.restful_web_services.domain.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.domain.shared.pagination.PageResult;
import io.github.higur.restful_web_services.infrastructure.user.http.mappers.UserMapperV2;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v2/users")
@Tag(name = "Users V2", description = "Endpoints for managing users - V2")
public class UserControllerV2 {

    private final CreateUser createUser;
    private final GetUserById getUserById;
    private final GetAllUsers getAllUsers;
    private final UpdateUser updateUser;
    private final DeleteUser deleteUser;

    public UserControllerV2(CreateUser createUser, GetUserById getUserById,
                            GetAllUsers getAllUsers, UpdateUser updateUser,
                            DeleteUser deleteUser) {
        this.createUser = createUser;
        this.getUserById = getUserById;
        this.getAllUsers = getAllUsers;
        this.updateUser = updateUser;
        this.deleteUser = deleteUser;
    }

    @Operation(summary = "Create a new user - V2")
    @PostMapping
    public ResponseEntity<UserResponseV2> create(@RequestBody CreateUserRequestV2 request){
        var response = createUser.execute(UserMapperV2.toV1Request(request));
        var location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(UserMapperV2.toResponse(response));
    }

    @Operation(summary = "Get a user by ID - V2")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseV2> findById(@PathVariable Long id){
        return ResponseEntity.ok(UserMapperV2.toResponse(getUserById.execute(id)));
    }

    @Operation(summary = "Get all users with pagination - V2")
    @GetMapping
    public ResponseEntity<PageResult<UserResponseV2>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageRequest = new PageRequest(page, size);
        var result = getAllUsers.execute(pageRequest);
        var content = result.getContent().stream()
                .map(UserMapperV2::toResponse)
                .toList();
        return ResponseEntity.ok(new PageResult<>(content, result.getPage(), result.getSize(), result.getTotalElements()));
    }

    @Operation(summary = "Update a user - V2")
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseV2> update(@PathVariable Long id, @RequestBody UpdateUserRequestV2 request){
        return ResponseEntity.ok(UserMapperV2.toResponse(updateUser.execute(id, UserMapperV2.toV1Request(request))));
    }

    @Operation(summary = "Delete a user - V2")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        deleteUser.execute(id);
        return ResponseEntity.noContent().build();
    }
}
