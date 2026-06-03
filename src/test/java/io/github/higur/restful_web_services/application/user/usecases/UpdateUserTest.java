package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.request.UpdateUserRequestV1;
import io.github.higur.restful_web_services.domain.shared.exceptions.DomainException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.domain.user.validators.UserValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UpdateUserTest {

    @Mock
    private UserRepository repository;

    @Mock
    private MessageResolver messageResolver;

    private UpdateUser updateUser;

    @BeforeEach
    void setUp() {
       var validator = new UserValidator(messageResolver);
       updateUser = new UpdateUser(repository, validator, messageResolver);
    }

    @Test
    void shouldUpdateUserSuccessfully() {
        var existing = User.reconstitute(1L, "John Doe", "john@example.com", "Password@123", "(11) 99999-9999", LocalDate.of(1990, 1, 1), UserRole.USER, true);
        var request = new UpdateUserRequestV1("John Updated", "john.updated@example.com", "(11) 99999-9999", LocalDate.of(1990, 1, 1));
        var updated = User.reconstitute(1L, "John Updated", "john.updated@example.com", "Password@123", "(11) 99999-9999", LocalDate.of(1990, 1, 1), UserRole.USER, true);

        when(messageResolver.getCurrentLocale()).thenReturn(new Locale("pt", "BR"));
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
        when(messageResolver.resolve(any(), any())).thenReturn("error message");
        var request = new UpdateUserRequestV1("John Updated", "john.updated@example.com", null, LocalDate.of(1990, 1, 1));

        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(DomainException.class, () -> updateUser.execute(1L, request));
        verify(repository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowWhenNameIsInvalid() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        var existing = User.reconstitute(1L, "John Doe", "john@example.com", "hashedPassword", "(11) 99999-9999", LocalDate.of(1990, 1, 1), UserRole.USER, true);
        var request = new UpdateUserRequestV1("J", "john@example.com", null, LocalDate.of(1990, 1, 1));

        when(repository.findById(1L)).thenReturn(Optional.of(existing));

        assertThrows(DomainException.class, () -> updateUser.execute(1L, request));
        verify(repository, never()).save(any(User.class));
    }
}
