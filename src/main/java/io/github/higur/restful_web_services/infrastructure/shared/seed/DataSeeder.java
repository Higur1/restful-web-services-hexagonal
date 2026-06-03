package io.github.higur.restful_web_services.infrastructure.shared.seed;

import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.infrastructure.user.persistence.entities.UserEntity;
import io.github.higur.restful_web_services.infrastructure.user.persistence.repositories.SpringUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {

    private final SpringUserRepository repository;
    private final PasswordEncoder passwordEncoder;


    public DataSeeder(SpringUserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if(repository.count() > 0) return;

        repository.saveAll(List.of(
                new UserEntity(null, "Admin User", "admin@example.com", passwordEncoder.encode("Admin@123"), "(11) 99999-0001", LocalDate.of(1990, 1, 1), UserRole.ADMIN, true),
                new UserEntity(null, "Mod User", "mod@example.com", passwordEncoder.encode("Mod@123"), "(11) 99999-0002", LocalDate.of(1992, 5, 10), UserRole.MODERATOR, true),
                new UserEntity(null, "John Doe", "john@example.com", passwordEncoder.encode("User@123"), "(11) 99999-0003", LocalDate.of(1995, 3, 15), UserRole.USER, true),
                new UserEntity(null, "Jane Doe", "jane@example.com", passwordEncoder.encode("User@123"), "(11) 99999-0004", LocalDate.of(1998, 7, 22), UserRole.USER, true)
        ));
    }
}
