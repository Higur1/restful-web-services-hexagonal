package io.github.higur.restful_web_services.domain.post.entities;

import io.github.higur.restful_web_services.domain.post.enums.PostStatus;
import io.github.higur.restful_web_services.testsupport.builders.PostTestBuilder;
import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

public class PostTest {

    @Test
    void givenContentAndAuthor_whenCreate_thenStartsWithNullIdAndStatusActive(){
        var author = UserTestBuilder.aUser().build();

        var post = Post.create("Hello, world!", author);

        assertThat(post.getId()).isNull();
        assertThat(post.getStatus()).isEqualTo(PostStatus.ACTIVE);
    }

    @Test
    void givenContentAndAuthor_whenCreate_thenContentAuthorAndCreatedAtAreSet(){
        var author = UserTestBuilder.aUser().build();
        var before = LocalDateTime.now();

        var post = Post.create("Hello, world!", author);

        var after = LocalDateTime.now();

        assertThat(post.getContent()).isEqualTo("Hello, world!");
        assertThat(post.getAuthor()).isEqualTo(author);
        assertThat(post.getCreatedAt()).isBetween(before, after);
    }

    @Test
    void givenStoreData_whenReconstitute_thenAllFieldsMatchGivenValues(){
        var author = UserTestBuilder.aUser().build();
        var createdAt = LocalDateTime.of(2023, 5, 10,14,30);

        var post = Post.reconstitute(10L, "Stored content", createdAt, PostStatus.INACTIVE, author);

        assertThat(post.getId()).isEqualTo(10L);
        assertThat(post.getContent()).isEqualTo("Stored content");
        assertThat(post.getCreatedAt()).isEqualTo(createdAt);
        assertThat(post.getStatus()).isEqualTo(PostStatus.INACTIVE);
        assertThat(post.getAuthor()).isEqualTo(author);
    }

    @Test
    void givenInactivePost_whenActivate_thenReturnsNewInstanceWithStatusActive(){
        var inactivePost = PostTestBuilder.aPost().withStatus(PostStatus.INACTIVE).build();

        var activatedPost = inactivePost.activate();

        assertThat(activatedPost.getStatus()).isEqualTo(PostStatus.ACTIVE);
        assertThat(activatedPost).isNotSameAs(inactivePost);
    }

    @Test
    void givenActivePost_whenDeactivate_thenReturnsNewInstanceWithStatusInactive(){
        var activePost = PostTestBuilder.aPost().withStatus(PostStatus.ACTIVE).build();

        var deactivatedPost = activePost.deactivate();

        assertThat(deactivatedPost.getStatus()).isEqualTo(PostStatus.INACTIVE);
        assertThat(deactivatedPost).isNotSameAs(activePost);
    }

    @Test
    void givenPost_whenActivateOrDeactivate_thenIdContentAuthorAndCreatedAtArePreserved(){
        var author = UserTestBuilder.aUser().build();
        var createdAt = LocalDateTime.of(2023, 5,10,14,30);
        var post = PostTestBuilder.aPost().withId(5L).withContent("Some text").withAuthor(author).withCreatedAt(createdAt).build();

        var activatedPost = post.activate();

        assertThat(activatedPost.getId()).isEqualTo(5L);
        assertThat(activatedPost.getContent()).isEqualTo("Some text");
        assertThat(activatedPost.getAuthor()).isEqualTo(author);
        assertThat(activatedPost.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    void givenPostAuthoredByUser_whenBelongsToWithSameId_thenReturnsTrue(){
        var author = UserTestBuilder.aUser().withId(7L).build();
        var post = PostTestBuilder.aPost().withAuthor(author).build();

        assertThat(post.belongsTo(7L)).isTrue();
    }

    @Test
    void givenPostAuthoredByUser_whenBelongsToDifferentId_thenReturnsFalse(){
        var author = UserTestBuilder.aUser().withId(7L).build();
        var post = PostTestBuilder.aPost().withAuthor(author).build();

        assertThat(post.belongsTo(99L)).isFalse();
    }
}
