package io.github.higur.restful_web_services.application.post.mapper;

import io.github.higur.restful_web_services.domain.post.entities.Post;
import io.github.higur.restful_web_services.domain.post.enums.PostStatus;
import io.github.higur.restful_web_services.testsupport.builders.PostTestBuilder;
import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

public class PostMapperV1Test {

    private Post post;

    @BeforeEach
    void setUp() {
        var author = UserTestBuilder.aUser()
                .withId(2L)
                .withName("John Doe")
                .build();

        post = PostTestBuilder.aPost()
                .withId(1L)
                .withContent("Hello, world!")
                .withCreatedAt(LocalDateTime.of(2024, 1, 1, 12, 0))
                .withStatus(PostStatus.ACTIVE)
                .withAuthor(author)
                .build();
    }

    @Test
    void constructorShouldBeInstantiable() {
        assertThat(new PostMapperV1()).isNotNull();
    }

    @Test
    void givenPost_whenToDetailResponse_thenMapsAllFields() {
        var response = PostMapperV1.toDetailResponse(post);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.content()).isEqualTo("Hello, world!");
        assertThat(response.createdAt()).isEqualTo(LocalDateTime.of(2024, 1, 1, 12, 0));
        assertThat(response.status()).isEqualTo(PostStatus.ACTIVE);
        assertThat(response.authorId()).isEqualTo(2L);
        assertThat(response.authorName()).isEqualTo("John Doe");
    }

    @Test
    void givenPost_whenToSummaryResponse_thenMapsAllFields() {
        var response = PostMapperV1.toSummaryResponse(post);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.content()).isEqualTo("Hello, world!");
        assertThat(response.createdAt()).isEqualTo(LocalDateTime.of(2024, 1, 1, 12, 0));
        assertThat(response.authorId()).isEqualTo(2L);
        assertThat(response.authorName()).isEqualTo("John Doe");
    }
}
