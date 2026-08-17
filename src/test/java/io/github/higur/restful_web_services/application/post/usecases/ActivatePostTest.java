package io.github.higur.restful_web_services.application.post.usecases;

import io.github.higur.restful_web_services.domain.post.entities.Post;
import io.github.higur.restful_web_services.domain.post.enums.PostStatus;
import io.github.higur.restful_web_services.domain.post.repositories.PostRepository;
import io.github.higur.restful_web_services.domain.shared.exceptions.ForbiddenException;
import io.github.higur.restful_web_services.domain.shared.exceptions.PostNotFoundException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.testsupport.builders.PostTestBuilder;
import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ActivatePostTest {

    private static final Long OWNER_ID = 1L;
    private static final Long OTHER_USER_ID = 2L;
    private static final Long POST_ID = 10L;
    private static final Long MISSING_POST_ID = 99L;

    @Mock
    private PostRepository postRepository;

    @Mock
    private MessageResolver messageResolver;

    private ActivatePost activatePost;

    @BeforeEach
    void setUp() {
        activatePost = new ActivatePost(postRepository, messageResolver);
        lenient().when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void givenOwnerWithoutPermissionFlag_whenExecute_thenActivatesPost() {
        var owner = UserTestBuilder.aUser().withId(OWNER_ID).build();
        var post = PostTestBuilder.aPost().withId(POST_ID).withAuthor(owner).withStatus(PostStatus.INACTIVE).build();
        when(postRepository.findById(POST_ID)).thenReturn(Optional.of(post));

        activatePost.execute(POST_ID, OWNER_ID, false);

        var captor = ArgumentCaptor.forClass(Post.class);
        verify(postRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(PostStatus.ACTIVE);
    }

    @Test
    void givenNonOwnerWithPermissionFlag_whenExecute_thenActivatesPost() {
        var owner = UserTestBuilder.aUser().withId(OWNER_ID).build();
        var post = PostTestBuilder.aPost().withId(POST_ID).withAuthor(owner).withStatus(PostStatus.INACTIVE).build();
        when(postRepository.findById(POST_ID)).thenReturn(Optional.of(post));

        activatePost.execute(POST_ID, OTHER_USER_ID, true);

        verify(postRepository).save(any(Post.class));
    }

    @Test
    void givenNonOwnerWithoutPermissionFlag_whenExecute_thenThrowsForbiddenExceptionAndNeverSaves() {
        var owner = UserTestBuilder.aUser().withId(OWNER_ID).build();
        var post = PostTestBuilder.aPost().withId(POST_ID).withAuthor(owner).build();
        when(postRepository.findById(POST_ID)).thenReturn(Optional.of(post));
        when(messageResolver.resolve("post.activate.forbidden")).thenReturn("forbidden");

        assertThatExceptionOfType(ForbiddenException.class)
                .isThrownBy(() -> activatePost.execute(POST_ID, OTHER_USER_ID, false))
                .withMessage("forbidden");
        verify(postRepository, never()).save(any());
    }

    @Test
    void givenNonExistingPost_whenExecute_thenThrowsPostNotFoundExceptionAndNeverSaves() {
        when(postRepository.findById(MISSING_POST_ID)).thenReturn(Optional.empty());
        when(messageResolver.resolve("post.not.found", MISSING_POST_ID)).thenReturn("post not found");

        assertThatExceptionOfType(PostNotFoundException.class)
                .isThrownBy(() -> activatePost.execute(MISSING_POST_ID, OWNER_ID, false))
                .withMessage("post not found");
        verify(postRepository, never()).save(any());
    }
}
