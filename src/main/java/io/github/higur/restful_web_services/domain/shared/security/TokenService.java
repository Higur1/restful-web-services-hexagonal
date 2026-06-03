package io.github.higur.restful_web_services.domain.shared.security;

public interface TokenService {
    String generateToken(String email, String role);
    String extractEmail(String token);
    String extractRole(String token);
    boolean isTokenValid(String token);
}
