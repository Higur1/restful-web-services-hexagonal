package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.request.CreateUserRequestV1;
import io.github.higur.restful_web_services.domain.shared.security.PasswordHasher;
import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.domain.user.validators.UserValidator;
import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CreateUserTest {

    private static final CreateUserRequestV1 VALID_REQUEST = new CreateUserRequestV1(
            "John Doe",
            "john@example.com",
            "plainPassword123",
            "+5511912345678",
            LocalDate.of(1990, 1, 1)
    );

    @Mock
    private UserRepository repository;

    @Mock
    private UserValidator validator;

    @Mock
    private PasswordHasher passwordHasher;

    private CreateUser createUser;

    @BeforeEach
    void setUp() {
        createUser = new CreateUser(repository, validator, passwordHasher);
        lenient().when(passwordHasher.hash(anyString())).thenReturn("hashedPassword123");
        lenient().when(repository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void givenValidRequest_whenExecute_thenPasswordIsHashedBeforeSaving() {
        createUser.execute(VALID_REQUEST);

        verify(passwordHasher).hash("plainPassword123");

        var captor = ArgumentCaptor.forClass(User.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getPassword()).isEqualTo("hashedPassword123");
    }

    @Test
    void givenValidRequest_whenExecute_thenUserIsSavedWithRoleUser() {
        createUser.execute(VALID_REQUEST);

        var captor = ArgumentCaptor.forClass(User.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getRole()).isEqualTo(UserRole.USER);
    }

    @Test
    void givenValidRequest_whenExecute_thenValidatorIsCalledWithRequestFields(){
        createUser.execute(VALID_REQUEST);

        verify(validator).validate(
                VALID_REQUEST.name(),
                VALID_REQUEST.email(),
                VALID_REQUEST.phone(),
                VALID_REQUEST.birthDate()
        );
    }

    @Test
    void givenValidatorThrows_whenExecute_thenPropagatesExceptionAndNeverSaves() {
        doThrow(new RuntimeException("invalid")).when(validator).validate(anyString(), anyString(), any(), any());

        assertThatExceptionOfType(RuntimeException.class)
                .isThrownBy(() -> createUser.execute(VALID_REQUEST));
        verify(repository, never()).save(any());
    }

    @Test
    void givenValidRequest_whenExecute_thenSavedUserHasRequestFields() {
        createUser.execute(VALID_REQUEST);

        var captor = ArgumentCaptor.forClass(User.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo(VALID_REQUEST.name());
        assertThat(captor.getValue().getEmail()).isEqualTo(VALID_REQUEST.email());
        assertThat(captor.getValue().getPhone()).isEqualTo(VALID_REQUEST.phone());
        assertThat(captor.getValue().getBirthDate()).isEqualTo(VALID_REQUEST.birthDate());
    }

    @Test
    void givenSavedUserWithId_whenExecute_thenResponseReflectsSavedUserId() {
        when(repository.save(any(User.class))).thenReturn(UserTestBuilder.aUser().withId(5L).build());

        var response = createUser.execute(VALID_REQUEST);

        assertThat(response.id()).isEqualTo(5L);
    }
}