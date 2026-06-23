package io.github.higur.restful_web_services.domain.shared.security;

import io.github.higur.restful_web_services.domain.user.entities.User;

public interface AuthenticationService {
    User authenticate(String email, String password);
}
