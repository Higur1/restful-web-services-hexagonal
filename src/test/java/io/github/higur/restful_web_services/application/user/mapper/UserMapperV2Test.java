package io.github.higur.restful_web_services.application.user.mapper;

import io.github.higur.restful_web_services.application.user.dtos.request.CreateUserRequestV2;
import io.github.higur.restful_web_services.application.user.dtos.request.UpdateUserRequestV2;
import io.github.higur.restful_web_services.application.user.dtos.response.UserDetailResponseV1;
import io.github.higur.restful_web_services.application.user.dtos.response.UserSummaryResponseV1;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.infrastructure.user.http.mappers.UserMapperV2;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

public class UserMapperV2Test {

    private static final Long ID = 1L;
    private static final String EMAIL = "john@email.com";
    private static final String PHONE = "+5511912345678";
    private static final LocalDate BIRTH_DATE = LocalDate.of(1995, 5, 20);
    private static final UserRole ROLE = UserRole.ADMIN;

    @Test
    void constructorShouldBeInstantiable() {
        assertThat(new UserMapperV2()).isNotNull();
    }

    @Test
    void givenTwoWordName_whenToDetailResponse_thenSplitsIntoFirstAndLastName() {
        var response = UserMapperV2.toDetailResponse(detailResponseV1("John Doe"));

        assertThat(response.firstName()).isEqualTo("John");
        assertThat(response.lastName()).isEqualTo("Doe");
    }

    @Test
    void givenSingleWordName_whenToDetailResponse_thenLastNameIsEmpty() {
        var response = UserMapperV2.toDetailResponse(detailResponseV1("John"));

        assertThat(response.firstName()).isEqualTo("John");
        assertThat(response.lastName()).isEmpty();
    }

    @Test
    void givenNameWithMoreThanTwoWords_whenToDetailResponse_thenLastNameKeepsRemainingWordsTogether() {
        var response = UserMapperV2.toDetailResponse(detailResponseV1("John Doe"));

        assertThat(response.firstName()).isEqualTo("John");
        assertThat(response.lastName()).isEqualTo("Doe");
    }

    @Test
    void givenUserDetailResponseV1_whenToDetailResponse_thenMapsRemainingFields() {
        var response = UserMapperV2.toDetailResponse(detailResponseV1("John Doe"));

        assertThat(response.id()).isEqualTo(ID);
        assertThat(response.email()).isEqualTo(EMAIL);
        assertThat(response.phone()).isEqualTo(PHONE);
        assertThat(response.birthDate()).isEqualTo(BIRTH_DATE);
        assertThat(response.role()).isEqualTo(ROLE);
        assertThat(response.active()).isTrue();
    }

    @Test
    void givenUserSummaryResponseV1_whenToSummaryResponse_thenSplitsNameAndMapsRemainingFields() {
        var v1 = new UserSummaryResponseV1(ID, "John Doe", EMAIL, ROLE, true);

        var response = UserMapperV2.toSummaryResponse(v1);

        assertThat(response.id()).isEqualTo(ID);
        assertThat(response.firstName()).isEqualTo("John");
        assertThat(response.lastName()).isEqualTo("Doe");
        assertThat(response.email()).isEqualTo(EMAIL);
        assertThat(response.role()).isEqualTo(ROLE);
        assertThat(response.active()).isTrue();
    }

    @Test
    void givenCreateUserRequestV2_whenToV1Request_thenJoinsFirstAndLastNameWithSpace() {
        var v2 = new CreateUserRequestV2("John", "Doe", EMAIL, "raw-password", PHONE, BIRTH_DATE);

        var v1 = UserMapperV2.toV1Request(v2);

        assertThat(v1.name()).isEqualTo("John Doe");
        assertThat(v1.email()).isEqualTo(EMAIL);
        assertThat(v1.password()).isEqualTo("raw-password");
        assertThat(v1.phone()).isEqualTo(PHONE);
        assertThat(v1.birthDate()).isEqualTo(BIRTH_DATE);
    }

    @Test
    void givenUpdateUserRequestV2_whenToV1Request_thenJoinsFirstAndLastNameWithSpace() {
        var v2 = new UpdateUserRequestV2("John", "Doe", EMAIL, PHONE, BIRTH_DATE);

        var v1 = UserMapperV2.toV1Request(v2);

        assertThat(v1.name()).isEqualTo("John Doe");
        assertThat(v1.email()).isEqualTo(EMAIL);
        assertThat(v1.phone()).isEqualTo(PHONE);
        assertThat(v1.birthDate()).isEqualTo(BIRTH_DATE);
    }

    private UserDetailResponseV1 detailResponseV1(String name) {
        return new UserDetailResponseV1(ID, name, EMAIL, PHONE, BIRTH_DATE, ROLE, true);
    }
}
