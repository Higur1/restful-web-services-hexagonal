package io.github.higur.restful_web_services.infrastructure.shared.config;

import io.github.higur.restful_web_services.application.auth.usecases.Login;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.shared.security.AuthenticationService;
import io.github.higur.restful_web_services.domain.shared.security.TokenService;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AuthConfig {

    @Bean
    public Login login(
            AuthenticationService authenticationService,
            TokenService tokenService,
            UserRepository userRepository,
            MessageResolver messageResolver
    ){
        return new Login(authenticationService, tokenService, userRepository, messageResolver);
    }
}
