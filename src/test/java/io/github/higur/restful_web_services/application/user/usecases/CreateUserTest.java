package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.request.CreateUserRequestV1;
import io.github.higur.restful_web_services.domain.shared.exceptions.DomainException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.shared.security.PasswordHasher;
import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.domain.user.validators.UserValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CreateUserTest {

    @Mock
    private UserRepository repository;

    @Mock
    private MessageResolver messageResolver;

    @Mock
    private PasswordHasher passwordHasher;

    private CreateUser createUser;

    @BeforeEach
    void setUp(){
        var validator = new UserValidator(messageResolver);
        createUser = new CreateUser(repository, validator, passwordHasher);
    }

    @Test
    void shouldCreateUserSuccessfully(){
        var savedUser = User.reconstitute(
                1L,
                "John Doe",
                "john@example.com",
                "hashedPassword",
                "(11) 99999-9999",
                LocalDate.of(1990, 1, 1),
                UserRole.USER,
                true
                );

        when(passwordHasher.hash(any())).thenReturn("hashedPassword");
        when(messageResolver.getCurrentLocale()).thenReturn(new Locale("pt", "BR"));
        when(repository.save(any(User.class))).thenReturn(savedUser).thenReturn(savedUser);

        var request = new CreateUserRequestV1("John Doe", "john@example.com", "Password@123", "(11) 99999-9999", LocalDate.of(1990, 1, 1));
        var response = createUser.execute(request);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("John Doe", response.name());
        assertEquals("john@example.com", response.email());
        assertEquals(UserRole.USER, response.role());
        assertTrue(response.active());
        verify(repository, times(1)).save(any(User.class));
        verify(passwordHasher, times(1)).hash(any());
    }

    @Test
    void shouldThrowWhenNameIsInvalid() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        var request = new CreateUserRequestV1("J", "john@example.com", "Password@123", null, LocalDate.of(1990, 1, 1));

        assertThrows(DomainException.class, () -> createUser.execute(request));
        verify(repository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowWhenEmailIsInvalid() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        var request = new CreateUserRequestV1("John Doe", "invalid-email", "Password@123", null, LocalDate.of(1990, 1, 1));

        assertThrows(DomainException.class, () -> createUser.execute(request));
        verify(repository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowWhenUserIsUnderAge() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        var request = new CreateUserRequestV1("John Doe", "john@example.com", "Password@123", null, LocalDate.now().minusYears(17));

        assertThrows(DomainException.class, () -> createUser.execute(request));
        verify(repository, never()).save(any(User.class));
    }
}
