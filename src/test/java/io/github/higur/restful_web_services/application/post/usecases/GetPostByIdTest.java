package io.github.higur.restful_web_services.application.post.usecases;

import io.github.higur.restful_web_services.domain.post.repositories.PostRepository;
import io.github.higur.restful_web_services.domain.shared.exceptions.PostNotFoundException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.testsupport.builders.PostTestBuilder;
import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetPostByIdTest {

    private static final Long EXISTING_ID = 1L;
    private static final Long MISSING_ID = 99L;

    @Mock
    private PostRepository postRepository;

    @Mock
    private MessageResolver messageResolver;

    private GetPostById getPostById;

    @BeforeEach
    void setUp(){
        getPostById = new GetPostById(postRepository, messageResolver);
    }

    @Test
    void givenExistingPost_whenExecute_thenReturnsResponseWithMatchingFields(){
        var author = UserTestBuilder.aUser().withId(1L).withName("Carlos").build();
        var post = PostTestBuilder.aPost().withId(EXISTING_ID).withContent("Hello, world!").withAuthor(author).build();
        when(postRepository.findById(EXISTING_ID)).thenReturn(Optional.of(post));

        var response = getPostById.execute(EXISTING_ID);

        assertThat(response.id()).isEqualTo(EXISTING_ID);
        assertThat(response.content()).isEqualTo("Hello, world!");
        assertThat(response.authorId()).isEqualTo(1L);
        assertThat(response.authorName()).isEqualTo("Carlos");
    }

    @Test
    void givenNonExistingPost_whenExecute_thenThrowsPostNotFoundException(){
        when(postRepository.findById(MISSING_ID)).thenReturn(Optional.empty());
        when(messageResolver.resolve("post.not.found", MISSING_ID)).thenReturn("post not found");

        assertThatExceptionOfType(PostNotFoundException.class)
                .isThrownBy(() -> getPostById.execute(MISSING_ID))
                .withMessage("post not found");
    }
}
