package io.github.higur.restful_web_services.infrastructure.user.http.controllers;

import io.github.higur.restful_web_services.application.user.dtos.request.CreateUserRequestV1;
import io.github.higur.restful_web_services.application.user.dtos.request.UpdateUserRequestV1;
import io.github.higur.restful_web_services.application.user.dtos.response.UserResponseV1;
import io.github.higur.restful_web_services.application.user.usecases.*;
import io.github.higur.restful_web_services.domain.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.domain.shared.pagination.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users V1", description = "Endpoints for managing users - V1")
public class UserControllerV1 {

    private final CreateUser createUser;
    private final GetUserById getUserById;
    private final GetAllUsers getAllUsers;
    private final UpdateUser updateUser;
    private final DeleteUser deleteUser;

    public UserControllerV1(CreateUser createUser, GetUserById getUserById,
                            GetAllUsers getAllUsers, UpdateUser updateUser,
                            DeleteUser deleteUser) {
        this.createUser = createUser;
        this.getUserById = getUserById;
        this.getAllUsers = getAllUsers;
        this.updateUser = updateUser;
        this.deleteUser = deleteUser;
    }

    @Operation(summary = "Create a new user")
    @PostMapping
    public ResponseEntity<UserResponseV1> create(@RequestBody CreateUserRequestV1 request){
        return ResponseEntity.status(HttpStatus.CREATED).body(
                createUser.execute(request)
        );
    }

    @Operation(summary = "Get a user by ID")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseV1> findById(@PathVariable Long id){
        return ResponseEntity.ok(getUserById.execute(id));
    }

    @Operation(summary = "Get all users with pagination")
    @GetMapping
    public ResponseEntity<PageResult<UserResponseV1>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageRequest = new PageRequest(page, size);
        return ResponseEntity.ok(getAllUsers.execute(pageRequest));
    }

    @Operation(summary = "Update a user")
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseV1> update(@PathVariable Long id, @RequestBody UpdateUserRequestV1 request){
        return ResponseEntity.ok(updateUser.execute(id, request));
    }

    @Operation(summary = "Delete a user")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        deleteUser.execute(id);
        return ResponseEntity.noContent().build();
    }
}
