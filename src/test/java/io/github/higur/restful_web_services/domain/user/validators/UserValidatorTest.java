package io.github.higur.restful_web_services.domain.user.validators;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserValidatorTest {

    @Test
    void shouldNotThrowWhenDataIsValid() {
        assertDoesNotThrow(() ->
                UserValidator.validate("John Doe", "john@example.com", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenNameIsNull() {
        assertThrows(IllegalArgumentException.class, () ->
                UserValidator.validate(null, "john@example.com", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenNameIsBlank() {
        assertThrows(IllegalArgumentException.class, () ->
                UserValidator.validate("  ", "john@example.com", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenNameIsTooShort() {
        assertThrows(IllegalArgumentException.class, () ->
                UserValidator.validate("J", "john@example.com", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenEmailIsNull() {
        assertThrows(IllegalArgumentException.class, () ->
                UserValidator.validate("John Doe", null, LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenEmailIsInvalid() {
        assertThrows(IllegalArgumentException.class, () ->
                UserValidator.validate("John Doe", "invalid-email", LocalDate.of(1990, 1, 1))
        );
    }

    @Test
    void shouldThrowWhenBirthDateIsNull() {
        assertThrows(IllegalArgumentException.class, () ->
                UserValidator.validate("John Doe", "john@example.com", null)
        );
    }

    @Test
    void shouldThrowWhenBirthDateIsInTheFuture() {
        assertThrows(IllegalArgumentException.class, () ->
                UserValidator.validate("John Doe", "john@example.com", LocalDate.now().plusDays(1))
        );
    }

    @Test
    void shouldThrowWhenUserIsUnderAge() {
        assertThrows(IllegalArgumentException.class, () ->
                UserValidator.validate("John Doe", "john@example.com", LocalDate.now().minusYears(17))
        );
    }
}