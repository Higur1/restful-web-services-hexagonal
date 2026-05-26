package io.github.higur.restful_web_services.infrastructure.user.http.controllers;

import io.github.higur.restful_web_services.application.user.dtos.request.CreateUserRequest;
import io.github.higur.restful_web_services.application.user.dtos.request.UpdateUserRequest;
import io.github.higur.restful_web_services.application.user.dtos.response.UserResponse;
import io.github.higur.restful_web_services.application.user.usecases.*;
import io.github.higur.restful_web_services.domain.user.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.domain.user.shared.pagination.PageResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final CreateUser createUser;
    private final GetUserById getUserById;
    private final GetAllUsers getAllUsers;
    private final UpdateUser updateUser;
    private final DeleteUser deleteUser;

    public UserController(CreateUser createUser, GetUserById getUserById,
                          GetAllUsers getAllUsers, UpdateUser updateUser,
                          DeleteUser deleteUser) {
        this.createUser = createUser;
        this.getUserById = getUserById;
        this.getAllUsers = getAllUsers;
        this.updateUser = updateUser;
        this.deleteUser = deleteUser;
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@RequestBody CreateUserRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(
                createUser.execute(request)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> findById(@PathVariable Long id){
        return ResponseEntity.ok(getUserById.execute(id));
    }

    @GetMapping
    public ResponseEntity<PageResult<UserResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageRequest = new PageRequest(page, size);
        return ResponseEntity.ok(getAllUsers.execute(pageRequest));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> update(@PathVariable Long id, @RequestBody UpdateUserRequest request){
        return ResponseEntity.ok(updateUser.execute(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        deleteUser.execute(id);
        return ResponseEntity.noContent().build();
    }
}
