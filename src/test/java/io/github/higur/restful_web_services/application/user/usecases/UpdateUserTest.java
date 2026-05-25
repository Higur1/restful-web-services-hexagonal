package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.request.UpdateUserRequest;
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

public class UpdateUserTest {
    @Mock
    private UserRepository repository;

    @InjectMocks
    private UpdateUser updateUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldUpdateUserSuccessfully() {
        var existing = User.reconstitute(1L, "John Doe", "john@example.com", LocalDate.of(1990, 1, 1));
        var request = new UpdateUserRequest("John Updated", "john.updated@example.com", LocalDate.of(1990, 1, 1));
        var updated = User.reconstitute(1L, "John Updated", "john.updated@example.com", LocalDate.of(1990, 1, 1));

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(User.class))).thenReturn(updated);

        var response = updateUser.execute(1L, request);

        assertNotNull(response);
        assertEquals("John Updated", response.name());
        assertEquals("john.updated@example.com", response.email());
        verify(repository, times(1)).findById(1L);
        verify(repository, times(1)).save(any(User.class));
    }

    @Test
    void shouldThrowWhenUserNotFound() {
        var request = new UpdateUserRequest("John Updated", "john.updated@example.com", LocalDate.of(1990, 1, 1));

        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> updateUser.execute(1L, request));
        verify(repository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowWhenNameIsInvalid() {
        var existing = User.reconstitute(1L, "John Doe", "john@example.com", LocalDate.of(1990, 1, 1));
        var request = new UpdateUserRequest("J", "john@example.com", LocalDate.of(1990, 1, 1));

        when(repository.findById(1L)).thenReturn(Optional.of(existing));

        assertThrows(IllegalArgumentException.class, () -> updateUser.execute(1L, request));
        verify(repository, never()).save(any(User.class));
    }
}
