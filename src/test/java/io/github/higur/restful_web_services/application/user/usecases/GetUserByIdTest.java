package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class GetUserByIdTest {

    @Mock
    private UserRepository repository;

    @InjectMocks
    private GetUserById getUserById;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldReturnUserWhenFound() {
        var user = User.reconstitute(1L, "John Doe", "john@example.com", LocalDate.of(1990, 1, 1));

        when(repository.findById(1L)).thenReturn(Optional.of(user));

        var response = getUserById.execute(1L);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("John Doe", response.name());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowWhenUserNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> getUserById.execute(1L));
        verify(repository, times(1)).findById(1L);
    }
}
