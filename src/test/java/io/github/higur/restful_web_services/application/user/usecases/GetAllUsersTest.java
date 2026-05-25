package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class GetAllUsersTest {
    @Mock
    private UserRepository repository;

    @InjectMocks
    private GetAllUsers getAllUsers;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldReturnAllUsers() {
        var users = List.of(
                User.reconstitute(1L, "John Doe", "john@example.com", LocalDate.of(1990, 1, 1)),
                User.reconstitute(2L, "Jane Doe", "jane@example.com", LocalDate.of(1992, 5, 10))
        );

        when(repository.findAll()).thenReturn(users);

        var response = getAllUsers.execute();

        assertNotNull(response);
        assertEquals(2, response.size());
        verify(repository, times(1)).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoUsers() {
        when(repository.findAll()).thenReturn(List.of());

        var response = getAllUsers.execute();

        assertNotNull(response);
        assertTrue(response.isEmpty());
        verify(repository, times(1)).findAll();
    }
}
