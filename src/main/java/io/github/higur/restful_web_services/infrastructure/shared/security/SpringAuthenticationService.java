package io.github.higur.restful_web_services.infrastructure.shared.security;

import io.github.higur.restful_web_services.domain.shared.security.AuthenticationService;
import io.github.higur.restful_web_services.domain.user.entities.User;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class SpringAuthenticationService implements AuthenticationService {

    private final AuthenticationManager authenticationManager;

    public SpringAuthenticationService(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @Override
    public User authenticate(String email, String password) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );
        return((AuthenticateUser) authentication.getPrincipal()).getUser();
    }
}
