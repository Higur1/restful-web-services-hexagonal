package io.github.higur.restful_web_services.application.post.usecases;

import io.github.higur.restful_web_services.domain.post.repositories.PostRepository;
import io.github.higur.restful_web_services.domain.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.domain.shared.pagination.PageResult;
import io.github.higur.restful_web_services.testsupport.builders.PostTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetFeedTest {

    @Mock
    private PostRepository postRepository;

    private GetFeed getFeed;

    @BeforeEach
    void setUp() {
        getFeed = new GetFeed(postRepository);
    }

    @Test
    void givenPostsInRepository_whenExecute_thenReturnsMappedSummaryContent() {
        var post = PostTestBuilder.aPost().withId(1L).withContent("Hello, world!").build();
        var pageRequest = new PageRequest(0, 10);
        when(postRepository.findAll(pageRequest)).thenReturn(new PageResult<>(List.of(post), 0, 10, 1));

        var result = getFeed.execute(pageRequest);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().getFirst().id()).isEqualTo(1L);
        assertThat(result.getContent().getFirst().content()).isEqualTo("Hello, world!");
    }

    @Test
    void givenRepositoryPageMetadata_whenExecute_thenPropagatesPageAndSizeFromRequest() {
        var pageRequest = new PageRequest(2, 5);
        when(postRepository.findAll(pageRequest)).thenReturn(new PageResult<>(List.of(), 2, 5, 0));
        ;

        var result = getFeed.execute(pageRequest);

        assertThat(result.getPage()).isEqualTo(2);
        assertThat(result.getSize()).isEqualTo(5);
    }

    @Test
    void givenRepositoryTotalElements_whenExecute_thenPropagatesTotalElements() {
        var pageRequest = new PageRequest(0, 10);
        when(postRepository.findAll(pageRequest)).thenReturn(new PageResult<>(List.of(), 0, 10, 42));

        var result = getFeed.execute(pageRequest);

        assertThat(result.getTotalElements()).isEqualTo(42);
    }

    @Test
    void givenEmptyRepository_whenExecute_thenReturnsEmptyContent() {
        var pageRequest = new PageRequest(0, 10);
        when(postRepository.findAll(pageRequest)).thenReturn(new PageResult<>(List.of(), 0, 10, 0));

        var result = getFeed.execute(pageRequest);

        assertThat(result.getContent()).isEmpty();
    }
}
