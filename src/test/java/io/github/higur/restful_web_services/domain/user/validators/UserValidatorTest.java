package io.github.higur.restful_web_services.domain.user.validators;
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

    @Mock
    private UserValidator validator;

    @BeforeEach
    void setup(){
        when(messageResolver.resolve(any())).thenReturn("error message");
        when(messageResolver.resolve(any(), any())).thenReturn("error message");
    }

    @Test
    void shouldNotThrowWhenDataIsValid() {
        assertDoesNotThrow(() ->
                validator.validate("John Doe", "john@example.com", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenNameIsNull() {
        assertThrows(IllegalArgumentException.class, () ->
                validator.validate(null, "john@example.com", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenNameIsBlank() {
        assertThrows(IllegalArgumentException.class, () ->
                validator.validate("  ", "john@example.com", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenNameIsTooShort() {
        assertThrows(IllegalArgumentException.class, () ->
                validator.validate("J", "john@example.com", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenEmailIsNull() {
        assertThrows(IllegalArgumentException.class, () ->
                validator.validate("John Doe", null, LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenEmailIsInvalid() {
        assertThrows(IllegalArgumentException.class, () ->
                validator.validate("John Doe", "invalid-email", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenBirthDateIsNull() {
        assertThrows(IllegalArgumentException.class, () ->
                validator.validate("John Doe", "john@example.com", null)
        );
    }

    @Test
    void shouldThrowWhenBirthDateIsInTheFuture() {
        assertThrows(IllegalArgumentException.class, () ->
                validator.validate("John Doe", "john@example.com", LocalDate.now().plusDays(1))
        );
    }

    @Test
    void shouldThrowWhenUserIsUnderAge() {
        assertThrows(IllegalArgumentException.class, () ->
                validator.validate("John Doe", "john@example.com", LocalDate.now().minusYears(17))
        );
    }
}