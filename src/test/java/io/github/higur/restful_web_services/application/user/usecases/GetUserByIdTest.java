package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.domain.shared.exceptions.UserNotFoundException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GetUserByIdTest {

    @Mock
    private UserRepository repository;

    @Mock
    MessageResolver messageResolver;

    private GetUserById getUserById;

    @BeforeEach
    void setUp() {
       getUserById = new GetUserById(repository, messageResolver);
    }

    @Test
    void shouldReturnUserWhenFound() {
        var user = User.reconstitute(1L, "John Doe", "john@example.com", "hashedPassword", "(11) 99999-9999", LocalDate.of(1990, 1, 1), UserRole.USER, true);

        when(repository.findById(1L)).thenReturn(Optional.of(user));

        var response = getUserById.execute(1L);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("John Doe", response.name());
        assertEquals(UserRole.USER, response.role());
        assertTrue(response.active());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowWhenUserNotFound() {
        when(messageResolver.resolve(any(), any())).thenReturn("error message");
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> getUserById.execute(1L));
        verify(repository, times(1)).findById(1L);
    }
}
