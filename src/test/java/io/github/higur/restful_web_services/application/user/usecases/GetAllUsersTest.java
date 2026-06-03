package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.domain.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.domain.shared.pagination.PageResult;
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
    void shouldReturnPagedUsers() {
        var users = List.of(
                User.reconstitute(1L, "John Doe", "john@example.com", "Password@123", "(11) 99999-9999", LocalDate.of(1990, 1, 1), UserRole.USER, true),
                User.reconstitute(2L, "Jane Doe", "jane@example.com", "Password@123", "(11) 99999-9999", LocalDate.of(1992, 5, 10), UserRole.USER, true)
        );
        var pageRequest = new PageRequest(0, 10);
        var pageResult = new PageResult<>(users, 0, 10, 2L);

        when(repository.findAll(any(PageRequest.class))).thenReturn(pageResult);

        var response = getAllUsers.execute(pageRequest);

        assertNotNull(response);
        assertEquals(2, response.getContent().size());
        assertEquals(0, response.getPage());
        assertEquals(10, response.getSize());
        assertEquals(2L, response.getTotalElements());
        assertEquals(1, response.getTotalPages());
        verify(repository, times(1)).findAll(any(PageRequest.class));
    }

    @Test
    void shouldReturnEmptyPageWhenNoUsers() {
        var pageRequest = new PageRequest(0, 10);
        PageResult<User> pageResult = new PageResult<>(List.of(), 0, 10, 0L);

        when(repository.findAll(any())).thenReturn(pageResult);

        var response = getAllUsers.execute(pageRequest);

        assertNotNull(response);
        assertTrue(response.getContent().isEmpty());
        assertEquals(0L, response.getTotalElements());
        assertEquals(0, response.getTotalPages());
        verify(repository, times(1)).findAll(any(PageRequest.class));
    }
}
