package io.github.higur.restful_web_services.infrastructure.user.persistence.mappers;

import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.infrastructure.user.persistence.entities.UserEntity;
import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

public class UserEntityMapperTest {

    private static final Long ID = 1L;
    private static final String NAME = "John";
    private static final String EMAIL = "john@email.com";
    private static final String PASSWORD = "hashed-password";
    private static final String PHONE = "+5511912345678";
    private static final LocalDate BIRTH_DATE = LocalDate.of(1995, 5, 20);
    private static final UserRole ROLE = UserRole.ADMIN;

    @Test
    void constructorShouldBeInstantiable() {
        assertThat(new UserEntityMapper()).isNotNull();
    }

    @Test
    void givenUser_whenToEntity_thenMapsAllFields() {
        var user = UserTestBuilder.aUser()
                .withId(ID)
                .withName(NAME)
                .withEmail(EMAIL)
                .withPassword(PASSWORD)
                .withPhone(PHONE)
                .withBirthDate(BIRTH_DATE)
                .withRole(ROLE)
                .withActive(true)
                .build();

        var entity = UserEntityMapper.toEntity(user);

        assertThat(entity.getId()).isEqualTo(ID);
        assertThat(entity.getName()).isEqualTo(NAME);
        assertThat(entity.getEmail()).isEqualTo(EMAIL);
        assertThat(entity.getPassword()).isEqualTo(PASSWORD);
        assertThat(entity.getPhone()).isEqualTo(PHONE);
        assertThat(entity.getBirthDate()).isEqualTo(BIRTH_DATE);
        assertThat(entity.getId()).isEqualTo(ID);
        assertThat(entity.getId()).isEqualTo(ID);
    }

    @Test
    void givenUserEntity_whenToDomain_thenMapsAllFields() {
        var entity = new UserEntity(ID, NAME, EMAIL, PASSWORD, PHONE, BIRTH_DATE, ROLE, true);

        var user = UserEntityMapper.toDomain(entity);

        assertThat(user.getId()).isEqualTo(ID);
        assertThat(user.getName()).isEqualTo(NAME);
        assertThat(user.getEmail()).isEqualTo(EMAIL);
        assertThat(user.getPassword()).isEqualTo(PASSWORD);
        assertThat(user.getPhone()).isEqualTo(PHONE);
        assertThat(user.getBirthDate()).isEqualTo(BIRTH_DATE);
        assertThat(user.getRole()).isEqualTo(ROLE);
        assertThat(user.isActive()).isTrue();
    }
}
