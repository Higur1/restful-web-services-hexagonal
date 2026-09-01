package io.github.higur.restful_web_services.infrastructure.shared.config;

import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.infrastructure.shared.security.AuthenticateUser;
import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDetailsConfigTest {

    private static final String EXISTING_EMAIL = "carlos@example.com";
    private static final String MISSING_EMAIL = "missing@example.com";
    private static final String NOT_FOUND_MESSAGE = "User not found with email: missing@example.com";

    @Mock
    private UserRepository userRepository;

    @Mock
    private MessageResolver messageResolver;

    private UserDetailsService userDetailsService;

    @BeforeEach
    void setUp() {
        userDetailsService = new UserDetailsConfig(userRepository, messageResolver).userDetailsService();
    }

    @Test
    void givenExistingEmail_whenLoadUserByUsername_thenReturnsAuthenticateUserWrappingUser() {
        var user = UserTestBuilder.aUser().withEmail(EXISTING_EMAIL).build();
        when(userRepository.findByEmail(EXISTING_EMAIL)).thenReturn(Optional.of(user));

        var result = userDetailsService.loadUserByUsername(EXISTING_EMAIL);

        assertThat(result).isInstanceOf(AuthenticateUser.class);
        assertThat(((AuthenticateUser) result).getUser()).isEqualTo(user);
    }

    @Test
    void givenMissingEmail_whenLoadUserByUsername_thenThrowsUsernameNotFoundExceptionWithResolvedMessage() {
        when(userRepository.findByEmail(MISSING_EMAIL)).thenReturn(Optional.empty());
        when(messageResolver.resolve("user.not.found.email", MISSING_EMAIL)).thenReturn(NOT_FOUND_MESSAGE);

        assertThatExceptionOfType(UsernameNotFoundException.class)
                .isThrownBy(() -> userDetailsService.loadUserByUsername(MISSING_EMAIL))
                .withMessage(NOT_FOUND_MESSAGE);
    }
}