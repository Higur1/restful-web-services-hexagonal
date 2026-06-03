package io.github.higur.restful_web_services.infrastructure.shared.http.controller;

import io.github.higur.restful_web_services.application.auth.dtos.request.LoginRequest;
import io.github.higur.restful_web_services.application.auth.dtos.response.LoginResponse;
import io.github.higur.restful_web_services.application.auth.usecases.Login;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth", description = "Authentication endpoints")
public class AuthController {

    private final Login login;

    public AuthController(Login login) {
        this.login = login;
    }

    @Operation
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request){
        return ResponseEntity.ok(login.execute(request));
    }
}
