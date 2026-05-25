package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.request.CreateUserRequest;
import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class CreateUserTest {

    @Mock
    private UserRepository repository;

    @InjectMocks
    private CreateUser createUser;

    @BeforeEach
    void setUp(){
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldCreateUserSuccessfully(){
        var request = new CreateUserRequest("John Doe", "john@example.com", LocalDate.of(1990, 1, 1));
        var savedUser = User.reconstitute(1L, "John Doe", "john@example.com", LocalDate.of(1990, 1, 1));

        when(repository.save(any(User.class))).thenReturn(savedUser);

        var response = createUser.execute(request);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("John Doe", response.name());
        assertEquals("john@example.com", response.email());
        verify(repository, times(1)).save(any(User.class));
    }

    @Test
    void shouldThrowWhenNameIsInvalid() {
        var request = new CreateUserRequest("J", "john@example.com", LocalDate.of(1990, 1, 1));

        assertThrows(IllegalArgumentException.class, () -> createUser.execute(request));
        verify(repository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowWhenEmailIsInvalid() {
        var request = new CreateUserRequest("John Doe", "invalid-email", LocalDate.of(1990, 1, 1));

        assertThrows(IllegalArgumentException.class, () -> createUser.execute(request));
        verify(repository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowWhenUserIsUnderAge() {
        var request = new CreateUserRequest("John Doe", "john@example.com", LocalDate.now().minusYears(17));

        assertThrows(IllegalArgumentException.class, () -> createUser.execute(request));
        verify(repository, never()).save(any(User.class));
    }
}
