package io.github.higur.restful_web_services.infrastructure.shared.config;

import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.infrastructure.shared.security.AuthenticateUser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@Configuration
public class UserDetailsConfig {

    private final UserRepository userRepository;
    private final MessageResolver messageResolver;

    public UserDetailsConfig(UserRepository userRepository, MessageResolver messageResolver) {
        this.userRepository = userRepository;
        this.messageResolver = messageResolver;
    }

    @Bean
    public UserDetailsService userDetailsService(){
       return email -> userRepository.findByEmail(email)
               .map(AuthenticateUser::new)
               .orElseThrow(() -> new UsernameNotFoundException(
                       messageResolver.resolve("user.not.found.email", email)
               ));
    }
}
