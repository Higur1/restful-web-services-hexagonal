package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.domain.shared.exceptions.UserNotFoundException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetUserByIdTest {

    private static final Long EXISTING_ID = 1L;
    private static final Long MISSING_ID = 99L;

    @Mock
    private UserRepository repository;

    @Mock
    private MessageResolver messageResolver;

    private GetUserById getUserById;

    @BeforeEach
    void setUp() {
        getUserById = new GetUserById(repository, messageResolver);
    }

    @Test
    void givenExistingUser_whenExecute_thenReturnsResponseWithMatchingFields() {
        var user = UserTestBuilder.aUser().withId(EXISTING_ID).withName("Carlos").withEmail("carlos@example.com").build();
        when(repository.findById(EXISTING_ID)).thenReturn(Optional.of(user));

        var response = getUserById.execute(EXISTING_ID);

        assertThat(response.id()).isEqualTo(EXISTING_ID);
        assertThat(response.name()).isEqualTo("Carlos");
        assertThat(response.email()).isEqualTo("carlos@example.com");
    }

    @Test
    void givenNonExistingUser_whenExecute_thenThrowsUserNotFoundException() {
        when(repository.findById(MISSING_ID)).thenReturn(Optional.empty());

        assertThatExceptionOfType(UserNotFoundException.class)
                .isThrownBy(() -> getUserById.execute(MISSING_ID));
    }

    @Test
    void givenNonExistingUser_whenExecute_thenExceptionMessageComesFromResolver() {
        when(repository.findById(MISSING_ID)).thenReturn(Optional.empty());
        when(messageResolver.resolve("user.not.found", MISSING_ID)).thenReturn("user not found");

        assertThatExceptionOfType(UserNotFoundException.class)
                .isThrownBy(() -> getUserById.execute(MISSING_ID))
                .withMessage("user not found");
    }
}
