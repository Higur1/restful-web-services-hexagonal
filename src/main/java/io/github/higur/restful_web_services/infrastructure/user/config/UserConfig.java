package io.github.higur.restful_web_services.infrastructure.user.config;

import io.github.higur.restful_web_services.application.user.usecases.*;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.shared.security.PasswordHasher;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.domain.user.validators.UserValidator;
import io.github.higur.restful_web_services.infrastructure.shared.security.BcryptPasswordHasher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UserConfig {

    @Bean
    public UserValidator uservalidator(MessageResolver messageResolver){
        return new UserValidator(messageResolver);
    }

    @Bean
    public PasswordHasher passwordHasher(PasswordEncoder passwordEncoder){
        return new BcryptPasswordHasher(passwordEncoder);
    }

    @Bean
    public CreateUser createUser(UserRepository repository, UserValidator validator, PasswordHasher passwordHasher) {
        return new CreateUser(repository, validator, passwordHasher);
    }

    @Bean
    public GetUserById getUserById(UserRepository repository, MessageResolver messageResolver) {
        return new GetUserById(repository, messageResolver);
    }

    @Bean
    public GetAllUsers getAllUsers(UserRepository repository) {
        return new GetAllUsers(repository);
    }

    @Bean
    public UpdateUser updateUser(UserRepository repository, UserValidator validator, MessageResolver messageResolver) {
        return new UpdateUser(repository, validator, messageResolver);
    }

    @Bean
    public DeactivateUser deactivateUser(UserRepository repository, MessageResolver messageResolver){
        return new DeactivateUser(repository, messageResolver);
    }

    @Bean
    public ActivateUser activateUser(UserRepository repository, MessageResolver messageResolver){
        return new ActivateUser(repository, messageResolver);
    }
}
