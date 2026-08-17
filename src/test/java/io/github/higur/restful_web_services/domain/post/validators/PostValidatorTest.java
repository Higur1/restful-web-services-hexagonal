package io.github.higur.restful_web_services.domain.post.validators;

import io.github.higur.restful_web_services.domain.shared.exceptions.FieldViolation;
import io.github.higur.restful_web_services.domain.shared.exceptions.ValidationException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
public class PostValidatorTest {

    @Mock
    private MessageResolver messageResolver;

    private PostValidator validator;

    @BeforeEach
    void setUp(){
        lenient().when(messageResolver.resolve(anyString())).thenAnswer(invocation -> invocation.getArguments()[0]);
        validator = new PostValidator(messageResolver);
    }

    private void assertSingleFieldsViolation(ThrowingCallable action, String expectedField){
        assertThatExceptionOfType(ValidationException.class)
                .isThrownBy(action)
                .satisfies(ex -> assertThat(ex.getViolations())
                        .extracting(FieldViolation::field)
                        .containsExactly(expectedField));
    }

    @Test
    void givenNullContent_whenValidate_thenThrowsValidationExceptionWithContentViolation(){
        assertSingleFieldsViolation(() -> validator.validate(null), "content");
    }

    @Test
    void givenBlankContent_whenValidate_thenThrowsValidationExceptionWithContentViolation(){
        assertSingleFieldsViolation(() -> validator.validate("  "), "content");
    }

    @Test
    void givenContentLongerThan200Characters_whenValidate_thenThrowsValidationExceptionWithContentViolation(){
        var tooLong = "a".repeat(201);
        assertSingleFieldsViolation(() -> validator.validate(tooLong), "content");
    }

    @Test
    void givenContentWithExactly200Characters_whenValidate_thenDoesNotThrow(){
        var atLimit = "a".repeat(200);
        assertThatCode(() -> validator.validate(atLimit)).doesNotThrowAnyException();
    }

    @Test
    void givenValidContent_whenValidate_thenDoesNotThrow(){
        assertThatCode(() -> validator.validate("Hello, world!")).doesNotThrowAnyException();
    }
}
