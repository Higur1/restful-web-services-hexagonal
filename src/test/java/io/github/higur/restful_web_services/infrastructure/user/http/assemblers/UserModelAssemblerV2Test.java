package io.github.higur.restful_web_services.infrastructure.user.http.assemblers;

import io.github.higur.restful_web_services.application.user.dtos.response.UserDetailResponseV2;
import io.github.higur.restful_web_services.application.user.dtos.response.UserSummaryResponseV2;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

public class UserModelAssemblerV2Test {

    private static final Long USER_ID = 1L;
    private static final UserDetailResponseV2 DETAIL_RESPONSE_V_2 = new UserDetailResponseV2(
            USER_ID,
            "John",
            "Doe",
            "john@email.com",
            "+5511912345678",
            LocalDate.of(1995, 5, 20),
            UserRole.USER,
            true
    );
    private static final UserSummaryResponseV2 SUMMARY_RESPONSE_V_2 = new UserSummaryResponseV2(
            USER_ID,
            "John",
            "Doe",
            "john@email.com",
            UserRole.USER,
            true
    );

    private final UserModelAssemblerV2 assemblerV2 = new UserModelAssemblerV2();

    @BeforeEach
    void setUp() {
        var request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void givenUserDetailResponse_whenToDetailModel_thenWrapsContentUnchanged() {
        var model = assemblerV2.toDetailModel(DETAIL_RESPONSE_V_2);

        assertThat(model.getContent()).isEqualTo(DETAIL_RESPONSE_V_2);
    }

    @Test
    void givenUserDetailResponse_whenToDetailModel_thenContainsSelfAllUsersDeactivateAndActivateLinks() {
        var model = assemblerV2.toDetailModel(DETAIL_RESPONSE_V_2);

        assertThat(model.getLink("self")).isPresent();
        assertThat(model.getLink("self").get().getHref()).contains("/api/v2/users/" + USER_ID);
        assertThat(model.getLink("all-users")).isPresent();
        assertThat(model.getLink("all-users").get().getHref()).contains("/api/v2/users");
        assertThat(model.getLink("deactivate")).isPresent();
        assertThat(model.getLink("deactivate").get().getHref()).contains("/api/v2/users/" + USER_ID);
        assertThat(model.getLink("activate")).isPresent();
        assertThat(model.getLink("activate").get().getHref()).contains("/api/v2/users/" + USER_ID + "/activate");
    }

    @Test
    void givenUserSummaryResponse_whenToSummaryModel_thenWrapsContentUnchanged() {
        var model = assemblerV2.toSummaryModel(SUMMARY_RESPONSE_V_2);

        assertThat(model.getContent()).isEqualTo(SUMMARY_RESPONSE_V_2);
    }

    @Test
    void givenUserSummaryResponse_whenToSummaryModel_thenContainsSelfAndAllUsersLinksButNoActivateOrDeactivateLinks() {
        var model = assemblerV2.toSummaryModel(SUMMARY_RESPONSE_V_2);

        assertThat(model.getLink("self")).isPresent();
        assertThat(model.getLink("all-users")).isPresent();
        assertThat(model.getLink("deactivate")).isEmpty();
        assertThat(model.getLink("activate")).isEmpty();
    }
}
