package io.github.higur.restful_web_services.domain.user.entities;

import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.domain.user.validators.UserValidator;
import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class UserTest {

    private static final String VALID_NAME = "John Doe";
    private static final String VALID_EMAIL = "john@example.com";
    private static final String VALID_PASSWORD = "hashedPassword";
    private static final String VALID_PHONE = "+5511912345678";
    private static final LocalDate VALID_BIRTH_DATE = LocalDate.of(1990, 1, 1);

    @Mock
    private UserValidator validator;

    @Test
    void givenValidData_whenCreatingUser_thenValidatorIsCalledWithSameData() {
        createValidUser(UserRole.USER);

        verify(validator).validate(VALID_NAME, VALID_EMAIL, VALID_PHONE, VALID_BIRTH_DATE);
    }

    @Test
    void givenValidData_whenCreatingUser_thenUserStartsWithNullIdAndActiveTrue() {
        var user = createValidUser(UserRole.USER);

        assertThat(user.getId()).isNull();
        assertThat(user.isActive()).isTrue();
    }

    @Test
    void givenValidData_whenCreatingUser_thenAllFieldsAreSetCorrectly() {
        var user = createValidUser(UserRole.ADMIN);

        assertThat(user.getName()).isEqualTo(VALID_NAME);
        assertThat(user.getEmail()).isEqualTo(VALID_EMAIL);
        assertThat(user.getPassword()).isEqualTo(VALID_PASSWORD);
        assertThat(user.getPhone()).isEqualTo(VALID_PHONE);
        assertThat(user.getBirthDate()).isEqualTo(VALID_BIRTH_DATE);
        assertThat(user.getRole()).isEqualTo(UserRole.ADMIN);
    }

    @Test
    void givenValidatorThrows_whenCreatingUser_thenExceptionPropagates() {
        doThrow(new RuntimeException("invalid")).when(validator).validate(any(), any(), any(), any());

        assertThatThrownBy(() -> new User("A", "invalid", null, null, null, UserRole.USER, validator)).isInstanceOf(RuntimeException.class).hasMessage("invalid");
    }

    @Test
    void givenStoredData_whenReconstitute_thenAllFieldsMatchGivenValues() {
        var birthDate = LocalDate.of(1985, 5, 20);

        var user = User.reconstitute(10L, "Jane Doe", "jane@example.com", "hashed", "+14155550100", birthDate, UserRole.MODERATOR, false);

        assertThat(user.getId()).isEqualTo(10L);
        assertThat(user.getName()).isEqualTo("Jane Doe");
        assertThat(user.getEmail()).isEqualTo("jane@example.com");
        assertThat(user.getPassword()).isEqualTo("hashed");
        assertThat(user.getPhone()).isEqualTo("+14155550100");
        assertThat(user.getBirthDate()).isEqualTo(birthDate);
        assertThat(user.getRole()).isEqualTo(UserRole.MODERATOR);
        assertThat(user.isActive()).isFalse();
    }

    @Test
    void givenInvalidData_whenReconstitute_thenDoesNotValidate() {
        assertThatCode(() -> User.reconstitute(1L, null, "not-an-email", null, null, null, UserRole.USER, true)).doesNotThrowAnyException();
    }

    @Test
    void givenInactiveUser_whenActivate_thenReturnsNewInstanceWithActiveTrue() {
        var inactiveUser = UserTestBuilder.aUser().withActive(false).build();

        var activatedUser = inactiveUser.activate();

        assertThat(activatedUser.isActive()).isTrue();
        assertThat(activatedUser).isNotSameAs(inactiveUser);
    }

    @Test
    void givenUser_whenActivate_thenIdAndOtherFieldsArePreserved() {
        var user = UserTestBuilder.aUser().withId(7L).withName("Carlos").withActive(false).build();

        var activatedUser = user.activate();

        assertThat(activatedUser.getId()).isEqualTo(7L);
        assertThat(activatedUser.getName()).isEqualTo("Carlos");
        assertThat(activatedUser.getEmail()).isEqualTo(user.getEmail());
        assertThat(activatedUser.getPhone()).isEqualTo(user.getPhone());
        assertThat(activatedUser.getBirthDate()).isEqualTo(user.getBirthDate());
        assertThat(activatedUser.getRole()).isEqualTo(user.getRole());
    }

    @Test
    void givenActiveUser_whenDeactivate_thenReturnsNewInstanceWithActiveFalse() {
        var activeUser = UserTestBuilder.aUser().withActive(true).build();

        var deactivatedUser = activeUser.deactivate();

        assertThat(deactivatedUser.isActive()).isFalse();
        assertThat(deactivatedUser).isNotSameAs(activeUser);
    }

    @Test
    void givenUser_whenDeactivate_thenIdAndOtherFieldsArePreserved() {
        var user = UserTestBuilder.aUser().withId(7L).withName("Carlos").build();

        var deactivatedUser = user.deactivate();

        assertThat(deactivatedUser.getId()).isEqualTo(7L);
        assertThat(deactivatedUser.getName()).isEqualTo("Carlos");
        assertThat(deactivatedUser.getEmail()).isEqualTo(user.getEmail());
        assertThat(deactivatedUser.getPhone()).isEqualTo(user.getPhone());
        assertThat(deactivatedUser.getBirthDate()).isEqualTo(user.getBirthDate());
        assertThat(deactivatedUser.getRole()).isEqualTo(user.getRole());
    }

    private User createValidUser(UserRole role) {
        return new User(VALID_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PHONE, VALID_BIRTH_DATE, role, validator);
    }
}
