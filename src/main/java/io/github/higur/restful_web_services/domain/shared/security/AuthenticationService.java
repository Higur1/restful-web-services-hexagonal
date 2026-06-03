package io.github.higur.restful_web_services.domain.shared.security;

public interface AuthenticationService {
    String authenticate(String email, String password);
}
