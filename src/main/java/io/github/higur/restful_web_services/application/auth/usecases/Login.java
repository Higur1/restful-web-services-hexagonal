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
    private final UserRepository userRepository;
    private final MessageResolver messageResolver;

    public Login(AuthenticationService authenticationService, TokenService tokenService, UserRepository userRepository, MessageResolver messageResolver) {
        this.authenticationService = authenticationService;
        this.tokenService = tokenService;
        this.userRepository = userRepository;
        this.messageResolver = messageResolver;
    }

    public LoginResponse execute(LoginRequest request){
        var email = authenticationService.authenticate(request.email(), request.password());
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email, messageResolver));
        var token = tokenService.generateToken(user.getEmail(), user.getRole().name());
        return new LoginResponse(token, user.getRole().name());
    }
}
