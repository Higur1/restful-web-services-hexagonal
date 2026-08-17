package io.github.higur.restful_web_services.infrastructure.post.persistence.repositories;

import io.github.higur.restful_web_services.domain.post.enums.PostStatus;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.infrastructure.post.persistence.entities.PostEntity;
import io.github.higur.restful_web_services.infrastructure.user.persistence.entities.UserEntity;
import io.github.higur.restful_web_services.infrastructure.user.persistence.repositories.SpringUserRepository;
import io.github.higur.restful_web_services.testsupport.builders.PostTestBuilder;
import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PostRepositoryImplTest {

    private static final Long AUTHOR_ID = 2L;
    private static final Long POST_ID = 1L;
    private static final PageRequest PAGE_REQUEST = new PageRequest(0, 10);

    @Mock
    private SpringPostRepository springPostRepository;

    @Mock
    private SpringUserRepository springUserRepository;

    @Mock
    private MessageResolver messageResolver;

    private PostRepositoryImpl repository;

    private UserEntity authorEntity;

    @BeforeEach
    void setUp() {
        repository = new PostRepositoryImpl(springPostRepository, springUserRepository, messageResolver);
        authorEntity = new UserEntity(
                AUTHOR_ID,
                "John Doe",
                "john@email.com",
                "hashed-password",
                "+5511912345678",
                LocalDate.of(1995, 5, 20),
                UserRole.USER,
                true
        );
    }

    @Test
    void givenPostWithExistingAuthor_whenSave_thenSavesEntityAndReturnMappedPost() {
        var post = PostTestBuilder.aPost().withId(null).withAuthor(UserTestBuilder.aUser().withId(AUTHOR_ID).build()).build();
        var savedEntity = new PostEntity(POST_ID, post.getContent(), post.getCreatedAt(), post.getStatus(), authorEntity);

        when(springUserRepository.findById(AUTHOR_ID)).thenReturn(Optional.of(authorEntity));
        when(springPostRepository.save(any(PostEntity.class))).thenReturn(savedEntity);

        var result = repository.save(post);

        assertThat(result.getId()).isEqualTo(POST_ID);
        assertThat(result.getContent()).isEqualTo(post.getContent());
        assertThat(result.getAuthor().getId()).isEqualTo(AUTHOR_ID);
    }

    @Test
    void givenPostWithNonExistingAuthor_whenSave_thenThrowsRuntimeExceptionAndNeverSaves() {
        var post = PostTestBuilder.aPost().withAuthor(UserTestBuilder.aUser().withId(AUTHOR_ID).build()).build();
        when(springUserRepository.findById(AUTHOR_ID)).thenReturn(Optional.empty());
        when(messageResolver.resolve("user.not.found", AUTHOR_ID)).thenReturn("User not found with id: 2");

        assertThatExceptionOfType(RuntimeException.class)
                .isThrownBy(() -> repository.save(post))
                .withMessage("User not found with id: 2");
        verify(springPostRepository, never()).save(any());
    }

    @Test
    void givenExistingId_whenFindById_thenReturnsMappedPost() {
        when(springPostRepository.findById(POST_ID)).thenReturn(Optional.of(activePostEntity()));

        var result = repository.findById(POST_ID);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(POST_ID);
    }

    @Test
    void givenNonExistingId_whenFindById_thenReturnsEmpty() {
        when(springPostRepository.findById(POST_ID)).thenReturn(Optional.empty());

        var result = repository.findById(POST_ID);

        assertThat(result).isEmpty();
    }

    @Test
    void givenPageRequest_whenFindAll_thenQueriesByActiveStatusAndMapsPageContent() {
        when(springPostRepository.findAllByStatusOrderByCreatedAtDesc(eq(PostStatus.ACTIVE), any()))
                .thenReturn(pageOf(activePostEntity()));

        var result = repository.findAll(PAGE_REQUEST);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(POST_ID);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void givenAuthorIdAndPageRequest_whenFindByAuthorId_thenQueriesByAuthorAndActiveStatusAndMapsPageContent() {
        when(springPostRepository.findByAuthorIdAndStatusOrderByCreatedAtDesc(eq(AUTHOR_ID), eq(PostStatus.ACTIVE), any()))
                .thenReturn(pageOf(activePostEntity()));

        var result = repository.findByAuthorId(AUTHOR_ID, PAGE_REQUEST);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(POST_ID);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    private PostEntity activePostEntity() {
        return new PostEntity(
                POST_ID,
                "Hello, world!",
                LocalDateTime.of(2024, 1, 1, 12, 0),
                PostStatus.ACTIVE,
                authorEntity
        );
    }

    private PageImpl<PostEntity> pageOf(PostEntity entity) {
        return new PageImpl<>(List.of(entity));
    }
}
