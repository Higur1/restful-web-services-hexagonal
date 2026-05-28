package io.github.higur.restful_web_services.infrastructure.user.config;

import io.github.higur.restful_web_services.application.user.usecases.*;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.domain.user.validators.UserValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserConfig {

    @Bean
    public UserValidator uservalidator(MessageResolver messageResolver){
        return new UserValidator(messageResolver);
    }

    @Bean
    public CreateUser createUser(UserRepository repository, UserValidator validator) {
        return new CreateUser(repository, validator);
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
    public DeleteUser deleteUser(UserRepository repository, MessageResolver messageResolver) {
        return new DeleteUser(repository, messageResolver);
    }
}
