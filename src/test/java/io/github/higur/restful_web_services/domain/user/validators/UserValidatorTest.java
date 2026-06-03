package io.github.higur.restful_web_services.domain.user.validators;
import io.github.higur.restful_web_services.domain.shared.exceptions.DomainException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Locale;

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
        when(messageResolver.getCurrentLocale()).thenReturn(new Locale("pt", "BR"));
        assertDoesNotThrow(() ->
                validator.validate(
                        "John Doe",
                        "john@example.com",
                        "(11) 99999-9999",
                        LocalDate.of(1990, 1, 1)
                )
        );
    }

    @Test
    void shouldThrowWhenNameIsNull() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        assertThrows(DomainException.class, () ->
                validator.validate(null, "john@example.com", "(11) 99999-9999", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldNotThrowWhenPhoneIsNull(){
        assertDoesNotThrow(() -> validator.validate("John Doe", "john@example.com", null, LocalDate.of(1990, 1, 1)));
    }

    @Test
    void shouldThrowWhenNameIsBlank() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        assertThrows(DomainException.class, () ->
                validator.validate("  ", "john@example.com", "(11) 99999-9999", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenNameIsTooShort() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        assertThrows(DomainException.class, () ->
                validator.validate("J", "john@example.com", "(11) 99999-9999", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenEmailIsNull() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        assertThrows(DomainException.class, () ->
                validator.validate("John Doe", null, "(11) 99999-9999", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenEmailIsInvalid() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        assertThrows(DomainException.class, () ->
                validator.validate("John Doe", "invalid-email","(11) 99999-9999", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenBirthDateIsNull() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        when(messageResolver.getCurrentLocale()).thenReturn(new Locale("pt", "BR"));
        assertThrows(DomainException.class, () ->
                validator.validate("John Doe", "john@example.com", "(11) 99999-9999",null)
        );
    }

    @Test
    void shouldThrowWhenBirthDateIsInTheFuture() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        when(messageResolver.getCurrentLocale()).thenReturn(new Locale("pt", "BR"));
        assertThrows(DomainException.class, () ->
                validator.validate("John Doe", "john@example.com", "(11) 99999-9999", LocalDate.now().plusDays(1))
        );
    }

    @Test
    void shouldThrowWhenUserIsUnderAge() {
        when(messageResolver.resolve(any())).thenReturn("error message");
        when(messageResolver.getCurrentLocale()).thenReturn(new Locale("pt", "BR"));
        assertThrows(DomainException.class, () ->
                validator.validate("John Doe", "john@example.com", "(11) 99999-9999", LocalDate.now().minusYears(17))
        );
    }
}