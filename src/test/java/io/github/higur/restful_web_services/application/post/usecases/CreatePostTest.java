package io.github.higur.restful_web_services.application.post.usecases;

import io.github.higur.restful_web_services.application.post.dtos.request.CreatePostRequestV1;
import io.github.higur.restful_web_services.domain.post.entities.Post;
import io.github.higur.restful_web_services.domain.post.enums.PostStatus;
import io.github.higur.restful_web_services.domain.post.repositories.PostRepository;
import io.github.higur.restful_web_services.domain.post.validators.PostValidator;
import io.github.higur.restful_web_services.domain.shared.exceptions.UserNotFoundException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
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
public class CreatePostTest {

    private static final Long AUTHOR_ID = 1L;
    private static final Long MISSING_AUTHOR_ID = 99L;
    private static final CreatePostRequestV1 VALID_REQUEST = new CreatePostRequestV1("Hello, world!");

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PostValidator postValidator;

    @Mock
    private MessageResolver messageResolver;

    private CreatePost createPost;

    @BeforeEach
    void setUp() {
        createPost = new CreatePost(postRepository, userRepository, postValidator, messageResolver);
    }

    @Test
    void givenValidRequest_whenExecute_thenValidatorIsCalledWithContent() {
        var author = UserTestBuilder.aUser().withId(AUTHOR_ID).build();
        when(userRepository.findById(AUTHOR_ID)).thenReturn(Optional.of(author));
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        createPost.execute(AUTHOR_ID, VALID_REQUEST);

        verify(postValidator).validate(VALID_REQUEST.content());
    }

    @Test
    void givenValidatorRejectsContent_whenExecute_thenPropagatesExceptionAndNeverTouchesRepositories() {
        doThrow(new RuntimeException("invalid")).when(postValidator).validate(VALID_REQUEST.content());

        assertThatExceptionOfType(RuntimeException.class)
                .isThrownBy(() -> createPost.execute(AUTHOR_ID, VALID_REQUEST));
        verify(userRepository, never()).findById(any());
        verify(postRepository, never()).save(any());
    }

    @Test
    void givenNonExistingAuthor_whenExecute_thenThrowsUserNotFoundException() {
        when(userRepository.findById(MISSING_AUTHOR_ID)).thenReturn(Optional.empty());
        when(messageResolver.resolve("user.not.found", MISSING_AUTHOR_ID)).thenReturn("user not found");

        assertThatExceptionOfType(UserNotFoundException.class)
                .isThrownBy(() -> createPost.execute(MISSING_AUTHOR_ID, VALID_REQUEST))
                .withMessage("user not found");
        verify(postRepository, never()).save(any());
    }

    @Test
    void givenValidRequest_whenExecute_thenPostIsSavedWithContentAndAuthor() {
        var author = UserTestBuilder.aUser().withId(AUTHOR_ID).build();
        when(userRepository.findById(AUTHOR_ID)).thenReturn(Optional.of(author));
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        createPost.execute(AUTHOR_ID, VALID_REQUEST);

        var captor = ArgumentCaptor.forClass(Post.class);
        verify(postRepository).save(captor.capture());
        assertThat(captor.getValue().getContent()).isEqualTo(VALID_REQUEST.content());
        assertThat(captor.getValue().getAuthor()).isEqualTo(author);
        assertThat(captor.getValue().getStatus()).isEqualTo(PostStatus.ACTIVE);
    }

    @Test
    void givenSavedPost_whenExecute_thenResponseReflectsSavedPostFields() {
        var author = UserTestBuilder.aUser().withId(AUTHOR_ID).withName("Carlos").build();
        var savedPost = PostTestBuilder.aPost().withId(5L).withContent(VALID_REQUEST.content()).withAuthor(author).build();
        when(userRepository.findById(AUTHOR_ID)).thenReturn(Optional.of(author));
        when(postRepository.save(any(Post.class))).thenReturn(savedPost);

        var response = createPost.execute(AUTHOR_ID, VALID_REQUEST);

        assertThat(response.id()).isEqualTo(5L);
        assertThat(response.content()).isEqualTo(VALID_REQUEST.content());
        assertThat(response.authorId()).isEqualTo(AUTHOR_ID);
        assertThat(response.authorName()).isEqualTo("Carlos");
    }
}
