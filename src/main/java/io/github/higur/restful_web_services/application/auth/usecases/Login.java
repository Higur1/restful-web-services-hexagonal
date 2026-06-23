package io.github.higur.restful_web_services.application.auth.usecases;

import io.github.higur.restful_web_services.application.auth.dtos.request.LoginRequest;
import io.github.higur.restful_web_services.application.auth.dtos.response.LoginResponse;
import io.github.higur.restful_web_services.domain.shared.exceptions.UserNotFoundException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.shared.security.AuthenticationService;
import io.github.higur.restful_web_services.domain.shared.security.TokenService;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;

public class Login {

    private final AuthenticationService authenticationService;
    private final TokenService tokenService;

    public Login(AuthenticationService authenticationService, TokenService tokenService) {
        this.authenticationService = authenticationService;
        this.tokenService = tokenService;
    }

    public LoginResponse execute(LoginRequest request){
       var user = authenticationService.authenticate(request.email(), request.password());
       var token = tokenService.generateToken(user.getEmail(), user.getRole().name());
       return new LoginResponse(token, user.getRole().name());
    }
}
