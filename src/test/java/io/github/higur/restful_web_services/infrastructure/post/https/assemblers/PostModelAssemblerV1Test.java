package io.github.higur.restful_web_services.infrastructure.post.https.assemblers;

import io.github.higur.restful_web_services.application.post.dtos.response.PostDetailResponseV1;
import io.github.higur.restful_web_services.application.post.dtos.response.PostSummaryResponseV1;
import io.github.higur.restful_web_services.domain.post.enums.PostStatus;
import io.github.higur.restful_web_services.infrastructure.post.http.assemblers.PostModelAssemblerV1;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

public class PostModelAssemblerV1Test {

    private static final Long POST_ID = 1L;
    private static final PostDetailResponseV1 DETAIL_RESPONSE_V_1 = new PostDetailResponseV1(
            POST_ID,
            "Hello, world!",
            LocalDateTime.of(2024, 1, 1, 12, 0),
            PostStatus.ACTIVE,
            2L,
            "John"
    );
    private static final PostSummaryResponseV1 SUMMARY_RESPONSE_V_1 = new PostSummaryResponseV1(
            POST_ID,
            "Hello, world!",
            LocalDateTime.of(2024, 1, 1, 12, 0),
            2L,
            "John"
    );

    private final PostModelAssemblerV1 assemblerV1 = new PostModelAssemblerV1();

    @Test
    void setUp() {
        var request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void givenPostDetailResponse_whenToDetailModel_thenWrapsContentUnchanged() {
        var model = assemblerV1.toDetailModel(DETAIL_RESPONSE_V_1);

        assertThat(model.getContent()).isEqualTo(DETAIL_RESPONSE_V_1);
    }

    @Test
    void givenPostDetailResponse_whenToDetailModel_thenContainsSelfFeedAndDeactivateLinks() {
        var model = assemblerV1.toDetailModel(DETAIL_RESPONSE_V_1);

        assertThat(model.getLink("self")).isPresent();
        assertThat(model.getLink("self").get().getHref()).contains("/api/v1/posts/" + POST_ID);
        assertThat(model.getLink("feed")).isPresent();
        assertThat(model.getLink("feed").get().getHref()).contains("/api/v1/posts");
        assertThat(model.getLink("deactivate")).isPresent();
        assertThat(model.getLink("deactivate").get().getHref()).contains("/api/v1/posts/" + POST_ID + "/deactivate");
    }

    @Test
    void givenPostSummaryResponse_whenToSummary_Model_thenWraps_ContentUnchanged() {
        var model = assemblerV1.toSummaryModel(SUMMARY_RESPONSE_V_1);

        assertThat(model.getContent()).isEqualTo(SUMMARY_RESPONSE_V_1);
    }

    @Test
    void givenPostSummaryResponse_whenToSummaryModel_thenContainsSelfAndFeedLinksButNoDeactivateLink() {
        var model = assemblerV1.toSummaryModel(SUMMARY_RESPONSE_V_1);

        assertThat(model.getLink("self")).isPresent();
        assertThat(model.getLink("self").get().getHref()).contains("/api/v1/posts/" + POST_ID);
        assertThat(model.getLink("feed")).isPresent();
        assertThat(model.getLink("deactivate")).isEmpty();
    }
}
