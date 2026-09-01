package io.github.higur.restful_web_services.infrastructure.shared.security;

import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class AuthenticateUserTest {

    @Test
    void givenUser_whenGetPassword_thenReturnsUserPassword() {
        var user = UserTestBuilder.aUser().withPassword("hashed-password").build();

        var authenticateUser = new AuthenticateUser(user);

        assertThat(authenticateUser.getPassword()).isEqualTo("hashed-password");
    }
}
