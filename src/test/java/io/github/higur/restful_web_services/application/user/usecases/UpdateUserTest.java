package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.request.UpdateUserRequestV1;
import io.github.higur.restful_web_services.domain.shared.exceptions.UserNotFoundException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UpdateUserTest {

    private static final Long EXISTING_ID = 1L;
    private static final Long MISSING_ID = 99L;
    private static final UpdateUserRequestV1 VALID_REQUEST = new UpdateUserRequestV1(
            "David Updated",
            "david.updated@example.com",
            "+5511987654321",
            LocalDate.of(1985,5,20)
    );

    @Mock
    private UserRepository repository;

    @Mock
    private UserValidator validator;

    @Mock
    private MessageResolver messageResolver;

    private UpdateUser updateUser;

    @BeforeEach
    void setUp(){
        updateUser = new UpdateUser(repository, validator, messageResolver);
        lenient().when(repository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void givenExistingUser_whenExecute_thenSavesUserWithRequestedFields(){
        var existing = UserTestBuilder.aUser().withId(EXISTING_ID).build();

        when(repository.findById(EXISTING_ID)).thenReturn(Optional.of(existing));

        updateUser.execute(EXISTING_ID, VALID_REQUEST);

        var captor = ArgumentCaptor.forClass(User.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo(VALID_REQUEST.name());
        assertThat(captor.getValue().getEmail()).isEqualTo(VALID_REQUEST.email());
        assertThat(captor.getValue().getPhone()).isEqualTo(VALID_REQUEST.phone());
        assertThat(captor.getValue().getBirthDate()).isEqualTo(VALID_REQUEST.birthDate());
    }

    @Test
    void givenExistingUser_whenExecute_thenPreservesPasswordRoleAndActiveFromExisting(){
        var existing = UserTestBuilder.aUser().withId(EXISTING_ID).withRole(UserRole.ADMIN).withActive(false).build();
        when(repository.findById(EXISTING_ID)).thenReturn(Optional.of(existing));

        updateUser.execute(EXISTING_ID, VALID_REQUEST);


        var captor = ArgumentCaptor.forClass(User.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getPassword()).isEqualTo(existing.getPassword());
        assertThat(captor.getValue().getRole()).isEqualTo(UserRole.ADMIN);
        assertThat(captor.getValue().isActive()).isFalse();
    }

    @Test
    void givenExistingUser_whenExecute_thenValidatesRequestFieldsBeforeSaving(){
        var existing = UserTestBuilder.aUser().withId(EXISTING_ID).build();
        when(repository.findById(EXISTING_ID)).thenReturn(Optional.of(existing));

        updateUser.execute(EXISTING_ID, VALID_REQUEST);

        verify(validator).validate(
                VALID_REQUEST.name(),
                VALID_REQUEST.email(),
                VALID_REQUEST.phone(),
                VALID_REQUEST.birthDate()
        );
    }

    @Test
    void givenValidatorRejectsRequest_whenExecute_thenPropagatesExceptionsAndNeverSaves(){
        var existing = UserTestBuilder.aUser().withId(EXISTING_ID).build();
        when(repository.findById(EXISTING_ID)).thenReturn(Optional.of(existing));
        doThrow(new RuntimeException("invalid")).when(validator).validate(anyString(), anyString(), any(), any());

        assertThatExceptionOfType(RuntimeException.class)
                .isThrownBy(() -> updateUser.execute(EXISTING_ID, VALID_REQUEST));
        verify(repository, never()).save(any());
    }

    @Test
    void givenNonExistingUser_whenExecute_thenThrowsUserNotFoundException(){
        when(repository.findById(MISSING_ID)).thenReturn(Optional.empty());
        when(messageResolver.resolve("user.not.found", MISSING_ID)).thenReturn("user not found");

        assertThatExceptionOfType(UserNotFoundException.class)
                .isThrownBy(() -> updateUser.execute(MISSING_ID, VALID_REQUEST))
                .withMessage("user not found");
        verify(repository, never()).save(any());
    }
}
