package io.github.higur.restful_web_services.infrastructure.user.persistence.repositories;

import io.github.higur.restful_web_services.domain.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.infrastructure.user.persistence.entities.UserEntity;
import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserRepositoryImplTest {

    private static final Long USER_ID = 1L;
    private static final String EMAIL = "john@email.com";
    private static final PageRequest PAGE_REQUEST = new PageRequest(0, 10);

    @Mock
    private SpringUserRepository springUserRepository;

    private UserRepository repository;

    @BeforeEach
    void setUp() {
        repository = new UserRepositoryImpl(springUserRepository);
    }

    @Test
    void givenUser_whenSave_thenSavesEntityAndReturnsMappedUser() {
        var user = UserTestBuilder.aUser().withId(null).build();
        var savedEntity = activeUserEntity();
        when(springUserRepository.save(any(UserEntity.class))).thenReturn(savedEntity);

        var result = repository.save(user);

        assertThat(result.getId()).isEqualTo(USER_ID);
        assertThat(result.getEmail()).isEqualTo(EMAIL);
    }

    @Test
    void givenExistingId_whenFindById_thenReturnsMappedUser() {
        when(springUserRepository.findById(USER_ID)).thenReturn(Optional.of(activeUserEntity()));

        var result = repository.findById(USER_ID);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(USER_ID);
    }

    @Test
    void givenNonExistingId_whenFindById_thenReturnsEmpty() {
        when(springUserRepository.findById(USER_ID)).thenReturn(Optional.empty());

        var result = repository.findById(USER_ID);

        assertThat(result).isEmpty();
    }

    @Test
    void givenPageRequest_whenFindAll_thenQueriesOnlyActiveUsersAndMapsPageContent() {
        when(springUserRepository.findAllByActiveTrue(any())).thenReturn(new PageImpl<>(List.of(activeUserEntity())));

        var result = repository.findAll(PAGE_REQUEST);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(USER_ID);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void givenExistingEmail_whenFindByEmail_thenReturnsMappedUser() {
        when(springUserRepository.findByEmail(EMAIL)).thenReturn(Optional.of(activeUserEntity()));

        var result = repository.findByEmail(EMAIL);

        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo(EMAIL);
    }

    @Test
    void givenNonExistingEmail_whenFindByEmail_thenReturnsEmpty() {
        when(springUserRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        var result = repository.findByEmail(EMAIL);

        assertThat(result).isEmpty();
    }

    private UserEntity activeUserEntity() {
        return new UserEntity(
                USER_ID,
                "John",
                EMAIL,
                "hashed-password",
                "+5511912345678",
                LocalDate.of(1995, 5, 20),
                UserRole.USER,
                true
        );
    }
}
