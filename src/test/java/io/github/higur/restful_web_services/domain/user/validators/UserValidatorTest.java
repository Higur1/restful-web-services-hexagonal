package io.github.higur.restful_web_services.domain.user.validators;

import io.github.higur.restful_web_services.domain.shared.exceptions.FieldViolation;
import io.github.higur.restful_web_services.domain.shared.exceptions.ValidationException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
public class UserValidatorTest {

    private static final String VALID_NAME = "John Doe";
    private static final String VALID_EMAIL = "john@example.com";
    private static final LocalDate VALID_BIRTH_DATE = LocalDate.now().minusYears(20);

    @Mock
    private MessageResolver messageResolver;

    private UserValidator validator;

    @BeforeEach
    void setUp() {
        lenient().when(messageResolver.resolve(anyString())).thenAnswer(invocation -> (String) invocation.getArguments()[0]);
        validator = new UserValidator(messageResolver);
    }

    private void assertSingleFieldViolation(ThrowingCallable action, String expectedField) {
        assertThatExceptionOfType(ValidationException.class)
                .isThrownBy(action)
                .satisfies(ex -> assertThat(ex.getViolations())
                        .extracting(FieldViolation::field)
                        .containsExactly(expectedField)
                );
    }

    @Test
    void givenNullName_whenValidate_thenThrowsValidationExceptionWithNameViolation() {
        assertSingleFieldViolation(
                () -> validator.validate(null, VALID_EMAIL, null, VALID_BIRTH_DATE), "name"
        );
    }

    @Test
    void givenNameWithOneCharacter_whenValidate_thenThrowsValidationExceptionWithNameViolation() {
        assertSingleFieldViolation(
                () -> validator.validate("A", VALID_EMAIL, null, VALID_BIRTH_DATE), "name"
        );
    }

    @Test
    void givenBlankName_whenValidate_thenThrowsValidationExceptionWithNameViolation() {
        assertSingleFieldViolation(
                () -> validator.validate("   ", VALID_EMAIL, null, VALID_BIRTH_DATE), "name"
        );
    }

    @Test
    void givenNullEmail_whenValidate_thenThrowsValidationExceptionWithEmailViolation() {
        assertSingleFieldViolation(
                () -> validator.validate(VALID_NAME, null, null, VALID_BIRTH_DATE), "email"
        );
    }

    @Test
    void givenBlankEmail_whenValidate_thenThrowsValidationExceptionWithEmailViolation() {
        assertSingleFieldViolation(
                () -> validator.validate(VALID_NAME, " ", null, VALID_BIRTH_DATE), "email"
        );
    }

    @Test
    void givenEmailWithoutAtSymbol_whenValidate_thenThrowsValidationExceptionWithEmailViolation() {
        assertSingleFieldViolation(
                () -> validator.validate(VALID_NAME, "john.example.com", null, VALID_BIRTH_DATE), "email"
        );
    }

    @Test
    void givenNullPhone_whenValidate_thenDoesNotThrow() {
        assertThatCode(() -> validator.validate(VALID_NAME, VALID_EMAIL, null, VALID_BIRTH_DATE))
                .doesNotThrowAnyException();
    }

    @Test
    void givenBlankPhone_whenValidate_thenDoesNotThrow() {
        assertThatCode(() -> validator.validate(VALID_NAME, VALID_EMAIL, "   ", VALID_BIRTH_DATE))
                .doesNotThrowAnyException();
    }

    @Test
    void givenValidBrazilianPhoneInE164Format_whenValidate_thenDoesNotThrow() {
        assertThatCode(() -> validator.validate(VALID_NAME, VALID_EMAIL, "+5511912345678", VALID_BIRTH_DATE))
                .doesNotThrowAnyException();
    }

    @Test
    void givenValidAmericanPhoneInE164Format_whenValidate_thenDoesNotThrow() {
        assertThatCode(() -> validator.validate(VALID_NAME, VALID_EMAIL, "+16502530000", VALID_BIRTH_DATE))
                .doesNotThrowAnyException();
    }

    @Test
    void givenPhoneWithoutCountryCodePrefix_whenValidate_thenThrowsValidationExceptionWithPhoneViolation() {
        assertSingleFieldViolation(
                () -> validator.validate(VALID_NAME, VALID_EMAIL, "11912345678", VALID_BIRTH_DATE), "phone"
        );
    }

    @Test
    void givenPhoneWithWrongDigitCountForCountryCode_whenValidate_thenThrowsValidationExceptionWithPhoneViolation() {
        assertSingleFieldViolation(
                () -> validator.validate(VALID_NAME, VALID_EMAIL, "+551191", VALID_BIRTH_DATE), "phone"
        );
    }

    @Test
    void givenNullBirthDate_whenValidate_thenThrowsValidationExceptionWithBirthDateViolation() {
        assertSingleFieldViolation(
                () -> validator.validate(VALID_NAME, VALID_EMAIL, null, null), "birthDate"
        );
    }

    @Test
    void givenFutureBirthDate_whenValidate_thenThrowsValidationExceptionWithBirthDateViolation() {
        var futureDate = LocalDate.now().plusDays(1);

        assertSingleFieldViolation(
                () -> validator.validate(VALID_NAME, VALID_EMAIL, null, futureDate), "birthDate"
        );
    }

    @Test
    void givenBirthDateUnderMinimumAge_whenValidate_thenThrowsValidationExceptionWithBirthDateViolation() {
        var almostAdultBirthDate = LocalDate.now().minusYears(18).plusDays(1);

        assertSingleFieldViolation(
                () -> validator.validate(VALID_NAME, VALID_EMAIL, null, almostAdultBirthDate), "birthDate"
        );
    }

    @Test
    void givenBirthDateExactlyAtMinimumAge_whenValidate_thenDoesNotThrow() {
        var exactlyEighteenBirthDate = LocalDate.now().minusYears(18);

        assertThatCode(
                () -> validator.validate(VALID_NAME, VALID_EMAIL, null, exactlyEighteenBirthDate)
        ).doesNotThrowAnyException();
    }

    @Test
    void givenMultipleInvalidFields_whenValidate_thenThrowsValidationExceptionWithAllViolations() {
        var futureDate = LocalDate.now().plusDays(1);

        assertThatExceptionOfType(ValidationException.class)
                .isThrownBy(() -> validator.validate(null, "not-an-email", null, futureDate))
                .satisfies(ex -> assertThat(ex.getViolations())
                        .extracting(FieldViolation::field)
                        .containsExactlyInAnyOrder("name", "email", "birthDate")
                );
    }

    @Test
    void givenInvalidFields_whenValidate_thenExceptionMessageIsGeneric() {
        assertThatExceptionOfType(ValidationException.class)
                .isThrownBy(() -> validator.validate(null, VALID_EMAIL, null, VALID_BIRTH_DATE))
                .withMessage("validation.failed");
    }

    @Test
    void givenAllValidFields_whenValidate_thenDoesNotThrow() {
        assertThatCode(() -> validator.validate(VALID_NAME, VALID_EMAIL, "+5511912345678", VALID_BIRTH_DATE))
                .doesNotThrowAnyException();
    }
}