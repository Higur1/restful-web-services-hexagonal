package io.github.higur.restful_web_services.domain.user.validators;
import io.github.higur.restful_web_services.domain.shared.exceptions.DomainException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserValidatorTest {

    @Mock
    private MessageResolver messageResolver;

    private UserValidator validator;

    @BeforeEach
    void setup(){
        validator = new UserValidator(messageResolver);
    }

    @Test
    void shouldNotThrowWhenDataIsValid() {
        assertDoesNotThrow(() ->
                validator.validate("John Doe", "john@example.com", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenNameIsNull() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        assertThrows(DomainException.class, () ->
                validator.validate(null, "john@example.com", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenNameIsBlank() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        assertThrows(DomainException.class, () ->
                validator.validate("  ", "john@example.com", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenNameIsTooShort() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        assertThrows(DomainException.class, () ->
                validator.validate("J", "john@example.com", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenEmailIsNull() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        assertThrows(DomainException.class, () ->
                validator.validate("John Doe", null, LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenEmailIsInvalid() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        assertThrows(DomainException.class, () ->
                validator.validate("John Doe", "invalid-email", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenBirthDateIsNull() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        assertThrows(DomainException.class, () ->
                validator.validate("John Doe", "john@example.com", null)
        );
    }

    @Test
    void shouldThrowWhenBirthDateIsInTheFuture() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        assertThrows(DomainException.class, () ->
                validator.validate("John Doe", "john@example.com", LocalDate.now().plusDays(1))
        );
    }

    @Test
    void shouldThrowWhenUserIsUnderAge() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        assertThrows(DomainException.class, () ->
                validator.validate("John Doe", "john@example.com", LocalDate.now().minusYears(17))
        );
    }
}