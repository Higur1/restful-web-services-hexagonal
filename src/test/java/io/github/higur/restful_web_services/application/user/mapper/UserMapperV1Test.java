package io.github.higur.restful_web_services.application.user.mapper;

import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

public class UserMapperV1Test {

    private User user;

    @BeforeEach
    void setUp() {
        user = UserTestBuilder.aUser()
                .withId(1L)
                .withName("John")
                .withEmail("john@email.com")
                .withPhone("+5511912345678")
                .withBirthDate(LocalDate.of(1995, 5, 20))
                .withRole(UserRole.ADMIN)
                .withActive(true)
                .build();
    }

    @Test
    void constructorShouldBeInstantiable() {
        assertThat(new UserMapperV1()).isNotNull();
    }

    @Test
    void givenUser_whenToDetailResponse_thenMapsAllFields() {
        var response = UserMapperV1.toDetailResponse(user);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("John");
        assertThat(response.email()).isEqualTo("john@email.com");
        assertThat(response.phone()).isEqualTo("+5511912345678");
        assertThat(response.birthDate()).isEqualTo(LocalDate.of(1995, 5, 20));
        assertThat(response.role()).isEqualTo(UserRole.ADMIN);
        assertThat(response.active()).isTrue();
    }

    @Test
    void givenUser_whenToSummaryResponse_thenMapsAllFields() {
        var response = UserMapperV1.toSummaryResponse(user);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("John");
        assertThat(response.email()).isEqualTo("john@email.com");
        assertThat(response.role()).isEqualTo(UserRole.ADMIN);
        assertThat(response.active()).isTrue();
    }
}
