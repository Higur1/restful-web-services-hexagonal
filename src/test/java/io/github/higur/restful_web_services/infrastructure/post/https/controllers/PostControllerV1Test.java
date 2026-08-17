package io.github.higur.restful_web_services.infrastructure.post.https.controllers;

import io.github.higur.restful_web_services.application.post.dtos.request.CreatePostRequestV1;
import io.github.higur.restful_web_services.application.post.dtos.response.PostDetailResponseV1;
import io.github.higur.restful_web_services.application.post.dtos.response.PostSummaryResponseV1;
import io.github.higur.restful_web_services.application.post.usecases.*;
import io.github.higur.restful_web_services.domain.post.enums.PostStatus;
import io.github.higur.restful_web_services.domain.shared.exceptions.DomainException;
import io.github.higur.restful_web_services.domain.shared.exceptions.ForbiddenException;
import io.github.higur.restful_web_services.domain.shared.exceptions.PostNotFoundException;
import io.github.higur.restful_web_services.domain.shared.pagination.PageResult;
import io.github.higur.restful_web_services.domain.shared.security.TokenService;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.infrastructure.post.http.assemblers.PostModelAssemblerV1;
import io.github.higur.restful_web_services.infrastructure.post.http.controllers.PostControllerV1;
import io.github.higur.restful_web_services.infrastructure.shared.http.handlers.GlobalExceptionHandler;
import io.github.higur.restful_web_services.infrastructure.shared.security.AuthenticateUser;
import io.github.higur.restful_web_services.infrastructure.shared.security.SecurityConfig;
import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@WebMvcTest(PostControllerV1.class)
@Import({GlobalExceptionHandler.class, PostModelAssemblerV1.class, SecurityConfig.class})
public class PostControllerV1Test {

    private static final String BEARER_TOKEN = "test-token";

    private static final PostDetailResponseV1 DETAIL_RESPONSE_V_1 =
            new PostDetailResponseV1(
                    1L,
                    "Hello world",
                    LocalDateTime.of(2024, 1, 1, 10, 0),
                    PostStatus.ACTIVE,
                    1L,
                    "John Doe"
            );

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private CreatePost createPost;

    @MockitoBean
    private ActivatePost activatePost;

    @MockitoBean
    private DeactivatePost deactivatePost;

    @MockitoBean
    private GetFeed getFeed;

    @MockitoBean
    private GetPostById getPostById;

    @MockitoBean
    private GetPostsByUser getPostsByUser;

    @MockitoBean
    private TokenService tokenService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @BeforeEach
    void setUpAuthentication() {
        var authenticatedUser = UserTestBuilder.aUser().withId(1L).withRole(UserRole.USER).build();
        lenient().when(tokenService.isTokenValid(BEARER_TOKEN)).thenReturn(true);
        lenient().when(tokenService.extractEmail(BEARER_TOKEN)).thenReturn(authenticatedUser.getEmail());
        lenient().when(userDetailsService.loadUserByUsername(authenticatedUser.getEmail()))
                .thenReturn(new AuthenticateUser(authenticatedUser));
    }

    @Test
    void shouldCreatePostAndReturn201() {
        when(createPost.execute(eq(1L), any(CreatePostRequestV1.class))).thenReturn(DETAIL_RESPONSE_V_1);

        assertThat(mvc.post().uri("/api/v1/posts")
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "content": "Hello world"
                        }
                        """))
                .hasStatus(201)
                .bodyJson()
                .hasPathSatisfying("$.id", id -> assertThat(id).isEqualTo(1))
                .hasPathSatisfying("$.content", content -> assertThat(content).isEqualTo("Hello world"))
                .hasPathSatisfying("$._links.self.href", href -> assertThat(href).asString().endsWith("/api/v1/posts/1"))
                .hasPathSatisfying("$._links.deactivate.href", href -> assertThat(href).asString().endsWith("/api/v1/posts/1/deactivate"));
    }

    @Test
    void shouldReturn400WhenCreateRequestIsInvalid() {
        when(createPost.execute(eq(1L), any(CreatePostRequestV1.class)))
                .thenThrow(new DomainException("Content is required"));

        assertThat(mvc.post().uri("/api/v1/posts")
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "content": ""
                        }
                        """))
                .hasStatus(400);
    }

    @Test
    void shouldReturn400WhenCreateRequestBodyIsMalformed() {
        assertThat(mvc.post().uri("/api/v1/posts")
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content("invalid json"))
                .hasStatus(400);
    }

    @Test
    void shouldActivatePostAndReturn204() {
        assertThat(mvc.patch().uri("/api/v1/posts/1/activate")
                .header("Authorization", "Bearer " + BEARER_TOKEN))
                .hasStatus(204);

        verify(activatePost).execute(eq(1L), eq(1L), eq(false));
    }

    @Test
    void shouldReturn404WhenActivatingNonExistingPost() {
        doThrow(new PostNotFoundException("Post not found"))
                .when(activatePost).execute(eq(99L), any(), anyBoolean());

        assertThat(mvc.patch().uri("/api/v1/posts/99/activate")
                .header("Authorization", "Bearer " + BEARER_TOKEN))
                .hasStatus(404);
    }

    @Test
    void shouldReturn403WhenActivatingPostOfAnotherUser() {
        doThrow(new ForbiddenException("You cannot activate this post"))
                .when(activatePost).execute(eq(1L), eq(1L), eq(false));

        assertThat(mvc.patch().uri("/api/v1/posts/1/activate")
                .header("Authorization", "Bearer " + BEARER_TOKEN))
                .hasStatus(403);
    }

    @Test
    void shouldDeactivatePostAndReturn204() {
        assertThat(mvc.patch().uri("/api/v1/posts/1/deactivate")
                .header("Authorization", "Bearer " + BEARER_TOKEN))
                .hasStatus(204);

        verify(deactivatePost).execute(eq(1L), eq(1L), eq(false));
    }

    @Test
    void shouldReturn404WhenDeactivatingNonExistingPost() {
        doThrow(new PostNotFoundException("Post not found"))
                .when(deactivatePost).execute(eq(99L), any(), anyBoolean());

        assertThat(mvc.patch().uri("/api/v1/posts/99/deactivate")
                .header("Authorization", "Bearer " + BEARER_TOKEN))
                .hasStatus(404);
    }

    @Test
    void shouldReturn403WhenDeactivatingPostOfAnotherUser() {
        doThrow(new ForbiddenException("You cannot deactivate this post"))
                .when(deactivatePost).execute(eq(1L), eq(1L), eq(false));

        assertThat(mvc.patch().uri("/api/v1/posts/1/deactivate")
                .header("Authorization", "Bearer " + BEARER_TOKEN))
                .hasStatus(403);
    }

    @Test
    void shouldFindPostByIdAndReturn200() {
        when(getPostById.execute(1L)).thenReturn(DETAIL_RESPONSE_V_1);

        assertThat(mvc.get().uri("/api/v1/posts/1")
                .header("Authorization", "Bearer " + BEARER_TOKEN))
                .hasStatus(200)
                .bodyJson()
                .hasPathSatisfying("$.id", id -> assertThat(id).isEqualTo(1))
                .hasPathSatisfying("$.content", content -> assertThat(content).isEqualTo("Hello world"));
    }

    @Test
    void shouldReturn404WhenPostToFindDoesNotExist() {
        when(getPostById.execute(99L)).thenThrow(new PostNotFoundException("Post not found"));

        assertThat(mvc.get().uri("/api/v1/posts/99")
                .header("Authorization", "Bearer " + BEARER_TOKEN))
                .hasStatus(404);
    }

    @Test
    void shouldGetFeedWithDefaultPaginationAndReturn200() {
        var summary = new PostSummaryResponseV1(1L, "Hello world", LocalDateTime.of(2024, 1, 1, 10, 0), 1L, "John Doe");
        when(getFeed.execute(argThat(p -> p.getPage() == 0 && p.getSize() == 10)))
                .thenReturn(new PageResult<>(List.of(summary), 0, 10, 1));

        assertThat(mvc.get().uri("/api/v1/posts")
                .header("Authorization", "Bearer " + BEARER_TOKEN))
                .hasStatus(200)
                .bodyJson()
                .hasPathSatisfying("$[0].id", id -> assertThat(id).isEqualTo(1));
    }

    @Test
    void shouldGetFeedWithCustomPaginationAndReturn200() {
        when(getFeed.execute(argThat(p -> p.getPage() == 2 && p.getSize() == 5)))
                .thenReturn(new PageResult<>(List.of(), 2, 5, 0));

        assertThat(mvc.get().uri("/api/v1/posts?page=2&size=5")
                .header("Authorization", "Bearer " + BEARER_TOKEN))
                .hasStatus(200);
    }

    @Test
    void shouldGetPostsByUserAndReturn200() {
        var summary = new PostSummaryResponseV1(1L, "Hello world", LocalDateTime.of(2024, 1, 1, 10, 0), 1L, "John Doe");
        when(getPostsByUser.execute(eq(1L), argThat(p -> p.getPage() == 0 && p.getSize() == 10)))
                .thenReturn(new PageResult<>(List.of(summary), 0, 10, 1));

        assertThat(mvc.get().uri("/api/v1/posts/user/1")
                .header("Authorization", "Bearer " + BEARER_TOKEN))
                .hasStatus(200)
                .bodyJson()
                .hasPathSatisfying("$[0].authorId", authorId -> assertThat(authorId).isEqualTo(1));
    }
}

