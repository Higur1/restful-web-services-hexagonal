package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.domain.shared.exceptions.UserNotFoundException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ActivateUserTest {

    private static final Long EXISTING_ID = 1L;
    private static final Long MISSING_ID = 99L;

    @Mock
    private UserRepository repository;

    @Mock
    private MessageResolver messageResolver;

    private ActivateUser activateUser;

    @BeforeEach
    void setUp() {
        activateUser = new ActivateUser(repository, messageResolver);
        lenient().when(repository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void givenExistingInactiveUser_whenExecute_thenSavesUserWithActiveTrue() {
        var inactiveUser = UserTestBuilder.aUser().withId(EXISTING_ID).withActive(false).build();

        when(repository.findById(EXISTING_ID)).thenReturn(Optional.of(inactiveUser));

        activateUser.execute(EXISTING_ID);

        var captor = ArgumentCaptor.forClass(User.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().isActive()).isTrue();
    }

    @Test
    void givenExistingUser_whenExecute_thenIdAndOtherFieldsArePreserved() {
        var user = UserTestBuilder.aUser().withId(EXISTING_ID).withName("Carlos").withActive(false).build();
        when(repository.findById(EXISTING_ID)).thenReturn(Optional.of(user));

        activateUser.execute(EXISTING_ID);

        var captor = ArgumentCaptor.forClass(User.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(EXISTING_ID);
        assertThat(captor.getValue().getName()).isEqualTo("Carlos");
    }

    @Test
    void givenSavedUser_whenExecute_thenResponseReflectsSavedUserFields() {
        var user = UserTestBuilder.aUser().withId(EXISTING_ID).withName("Carlos").withActive(false).build();
        when(repository.findById(EXISTING_ID)).thenReturn(Optional.of(user));

        var response = activateUser.execute(EXISTING_ID);

        assertThat(response.id()).isEqualTo(EXISTING_ID);
        assertThat(response.name()).isEqualTo("Carlos");
    }

    @Test
    void givenNonExistingUser_whenExecute_thenThrowsUserNotFoundException() {
        when(repository.findById(MISSING_ID)).thenReturn(Optional.empty());
        when(messageResolver.resolve("user.not.found", MISSING_ID)).thenReturn("user not found");

        assertThatExceptionOfType(UserNotFoundException.class)
                .isThrownBy(() -> activateUser.execute(MISSING_ID))
                .withMessage("user not found");
    }

    @Test
    void givenNonExistingUser_whenExecute_thenNeverCallsSave() {
        when(repository.findById(MISSING_ID)).thenReturn(Optional.empty());
        when(messageResolver.resolve("user.not.found", MISSING_ID)).thenReturn("user not found");

        try {
            activateUser.execute(MISSING_ID);
        } catch (UserNotFoundException ignored) {
        }

        verify(repository, never()).save(any());
    }
}
