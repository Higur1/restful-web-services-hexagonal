package io.github.higur.restful_web_services.infrastructure.shared.seed;

import io.github.higur.restful_web_services.domain.shared.security.PasswordHasher;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.infrastructure.user.persistence.entities.UserEntity;
import io.github.higur.restful_web_services.infrastructure.user.persistence.repositories.SpringUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DataSeederTest {

    @Mock
    private SpringUserRepository repository;

    @Mock
    private PasswordHasher passwordHasher;

    private DataSeeder dataSeeder;

    @BeforeEach
    void setUp() {
        dataSeeder = new DataSeeder(repository, passwordHasher);
    }

    @Test
    void givenExistingUsers_whenRun_thenDoesNotSeedData() throws Exception {
        when(repository.count()).thenReturn(1L);

        dataSeeder.run();

        verify(repository, never()).saveAll(anyList());
        verify(passwordHasher, never()).hash(anyString());
    }

    @Test
    void givenNoExistingUsers_whenRun_thenSeedsFourUsers() throws Exception {
        when(repository.count()).thenReturn(0L);
        when(passwordHasher.hash(anyString())).thenReturn("hashedPassword");

        dataSeeder.run();

        var captor = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(captor.capture());
        assertThat(captor.getValue()).hasSize(4);
    }

    @Test
    void givenNoExistingUsers_whenRun_thenHashesEachPlainPasswordBeforeSeeding() throws Exception {
        when(repository.count()).thenReturn(0L);
        when(passwordHasher.hash(anyString())).thenReturn("hashedPassword");

        dataSeeder.run();

        verify(passwordHasher).hash("Admin@123");
        verify(passwordHasher).hash("Mod@123");
        verify(passwordHasher, times(2)).hash("User@123");
    }

    @Test
    @SuppressWarnings("unchecked")
    void givenNoExistingUsers_whenRun_thenSeededUsersHaveExpectedRolesAndEmails() throws Exception {
        when(repository.count()).thenReturn(0L);
        when(passwordHasher.hash(anyString())).thenReturn("hashedPassword");

        dataSeeder.run();

        var captor = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(captor.capture());
        List<UserEntity> seededUsers = captor.getValue();

        assertThat(seededUsers)
                .extracting(UserEntity::getEmail)
                .containsExactlyInAnyOrder(
                        "admin@example.com",
                        "mod@example.com",
                        "john@example.com",
                        "jane@example.com"
                );
        assertThat(seededUsers)
                .allMatch(UserEntity::isActive);
    }

    @Test
    void givenNoExistingUsers_whenRun_thenSeededUsersHaveHashedPasswords() throws Exception {
        when(repository.count()).thenReturn(0L);
        when(passwordHasher.hash(anyString())).thenReturn("hashedPassword");

        dataSeeder.run();

        var captor = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(captor.capture());
        List<UserEntity> seededUsers = captor.getValue();

        assertThat(seededUsers)
                .extracting(UserEntity::getPassword)
                .containsOnly("hashedPassword");
    }

    @Test
    void givenEmptyRepository_whenRun_thenSeedsFourUsers() throws Exception {
        when(repository.count()).thenReturn(0L);
        when(passwordHasher.hash("Admin@123")).thenReturn("hashed-admin");
        when(passwordHasher.hash("Mod@123")).thenReturn("hashed-mod");
        when(passwordHasher.hash("User@123")).thenReturn("hashed-user");

        dataSeeder.run();

        var captor = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(captor.capture());
        List<UserEntity> seeded = captor.getValue();

        assertThat(seeded).hasSize(4);

        assertThat(seeded.get(0).getName()).isEqualTo("Admin User");
        assertThat(seeded.get(0).getEmail()).isEqualTo("admin@example.com");
        assertThat(seeded.get(0).getPassword()).isEqualTo("hashed-admin");
        assertThat(seeded.get(0).getPhone()).isEqualTo("(11) 99999-0001");
        assertThat(seeded.get(0).getBirthDate()).isEqualTo(LocalDate.of(1990, 1, 1));
        assertThat(seeded.get(0).getRole()).isEqualTo(UserRole.ADMIN);
        assertThat(seeded.get(0).isActive()).isTrue();

        assertThat(seeded.get(1).getName()).isEqualTo("Mod User");
        assertThat(seeded.get(1).getRole()).isEqualTo(UserRole.MODERATOR);
        assertThat(seeded.get(1).getPassword()).isEqualTo("hashed-mod");

        assertThat(seeded.get(2).getName()).isEqualTo("John Doe");
        assertThat(seeded.get(2).getRole()).isEqualTo(UserRole.USER);
        assertThat(seeded.get(2).getPassword()).isEqualTo("hashed-user");

        assertThat(seeded.get(3).getName()).isEqualTo("Jane Doe");
        assertThat(seeded.get(3).getRole()).isEqualTo(UserRole.USER);
        assertThat(seeded.get(3).getPassword()).isEqualTo("hashed-user");
    }

    @Test
    void givenNonEmptyRepository_whenRun_thenDoesNotSeed() throws Exception {
        when(repository.count()).thenReturn(1L);

        dataSeeder.run();

        verify(repository, never()).saveAll(any());
    }
}