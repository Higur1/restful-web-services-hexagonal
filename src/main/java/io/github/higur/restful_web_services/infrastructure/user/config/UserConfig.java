package io.github.higur.restful_web_services.infrastructure.user.config;

import io.github.higur.restful_web_services.application.user.usecases.*;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserConfig {

    @Bean
    public CreateUser createUser(UserRepository repository) {
        return new CreateUser(repository);
    }

    @Bean
    public GetUserById getUserById(UserRepository repository) {
        return new GetUserById(repository);
    }

    @Bean
    public GetAllUsers getAllUsers(UserRepository repository) {
        return new GetAllUsers(repository);
    }

    @Bean
    public UpdateUser updateUser(UserRepository repository) {
        return new UpdateUser(repository);
    }

    @Bean
    public DeleteUser deleteUser(UserRepository repository) {
        return new DeleteUser(repository);
    }
}
