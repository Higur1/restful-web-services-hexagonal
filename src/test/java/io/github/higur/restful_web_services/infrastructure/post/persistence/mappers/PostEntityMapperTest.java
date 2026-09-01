package io.github.higur.restful_web_services.infrastructure.post.persistence.mappers;

import io.github.higur.restful_web_services.domain.post.enums.PostStatus;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.infrastructure.post.persistence.entities.PostEntity;
import io.github.higur.restful_web_services.infrastructure.user.persistence.entities.UserEntity;
import io.github.higur.restful_web_services.testsupport.builders.PostTestBuilder;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

public class PostEntityMapperTest {

    private static final Long ID = 1L;
    private static final String CONTENT = "Hello, world!";
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2024, 1, 1, 12, 0);
    private static final PostStatus STATUS = PostStatus.ACTIVE;

    @Test
    void givenPost_whenToEntity_thenMapsAllFieldsAndKeepsGivenAuthorEntity() {
        var post = PostTestBuilder.aPost()
                .withId(ID)
                .withContent(CONTENT)
                .withCreatedAt(CREATED_AT)
                .withStatus(STATUS)
                .build();

        var authorEntity = new UserEntity(
                2L,
                "John",
                "john@email.com",
                "hashed-password",
                null,
                null,
                null,
                true
        );

        var entity = PostEntityMapper.toEntity(post, authorEntity);

        assertThat(entity.getId()).isEqualTo(ID);
        assertThat(entity.getContent()).isEqualTo(CONTENT);
        assertThat(entity.getCreatedAt()).isEqualTo(CREATED_AT);
        assertThat(entity.getStatus()).isEqualTo(STATUS);
        assertThat(entity.getAuthor()).isEqualTo(authorEntity);
    }

    @Test
    void constructorShouldBeInstantiable() {
        assertThat(new PostEntityMapper()).isNotNull();
    }

    @Test
    void givenPostEntity_whenToDomain_thenMapsAllFieldsAndAuthorViaUserEntityMapper() {
        var authorEntity = new UserEntity(
                2L, "John",
                "john@email.com",
                "hashed-password",
                "+5511912345678",
                LocalDate.of(1995, 5, 20),
                UserRole.USER,
                true
        );

        var entity = new PostEntity(ID, CONTENT, CREATED_AT, STATUS, authorEntity);

        var post = PostEntityMapper.toDomain(entity);

        assertThat(post.getId()).isEqualTo(ID);
        assertThat(post.getContent()).isEqualTo(CONTENT);
        assertThat(post.getCreatedAt()).isEqualTo(CREATED_AT);
        assertThat(post.getStatus()).isEqualTo(STATUS);
        assertThat(post.getAuthor().getId()).isEqualTo(authorEntity.getId());
        assertThat(post.getAuthor().getName()).isEqualTo(authorEntity.getName());
        assertThat(post.getAuthor().getEmail()).isEqualTo(authorEntity.getEmail());
    }
}
