package io.github.higur.restful_web_services.application.user.usecases;


import io.github.higur.restful_web_services.domain.shared.exceptions.UserNotFoundException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DeleteUserTest {

    @Mock
    private UserRepository repository;

    @Mock
    private MessageResolver messageResolver;

    private DeleteUser deleteUser;

    @BeforeEach
    void setUp() {
        deleteUser = new DeleteUser(repository, messageResolver);
    }

    @Test
    void shouldDeleteUserSuccessfully() {
        var user = User.reconstitute(1L, "John Doe", "john@example.com", LocalDate.of(1990, 1, 1));

        when(repository.findById(1L)).thenReturn(Optional.of(user));

        assertDoesNotThrow(() -> deleteUser.execute(1L));

        verify(repository, times(1)).findById(1L);
        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void shouldThrowWhenUserNotFound() {
        when(messageResolver.resolve(any(), any())).thenReturn("error message");
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> deleteUser.execute(1L));
        verify(repository, never()).deleteById(any());
    }
}
