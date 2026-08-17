package io.github.higur.restful_web_services.infrastructure.user.http.controllers;

import io.github.higur.restful_web_services.application.user.dtos.request.CreateUserRequestV1;
import io.github.higur.restful_web_services.application.user.dtos.request.UpdateUserRequestV1;
import io.github.higur.restful_web_services.application.user.dtos.response.UserDetailResponseV1;
import io.github.higur.restful_web_services.application.user.dtos.response.UserSummaryResponseV1;
import io.github.higur.restful_web_services.application.user.usecases.*;
import io.github.higur.restful_web_services.domain.shared.exceptions.DomainException;
import io.github.higur.restful_web_services.domain.shared.exceptions.UserNotFoundException;
import io.github.higur.restful_web_services.domain.shared.pagination.PageResult;
import io.github.higur.restful_web_services.domain.shared.security.TokenService;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.infrastructure.shared.http.handlers.GlobalExceptionHandler;
import io.github.higur.restful_web_services.infrastructure.shared.security.AuthenticateUser;
import io.github.higur.restful_web_services.infrastructure.user.http.assemblers.UserModelAssemblerV2;
import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@WebMvcTest(UserControllerV2.class)
@Import({GlobalExceptionHandler.class, UserModelAssemblerV2.class})
public class UserControllerV2Test {

    private static final String BEARER_TOKEN = "test-token";

    private static final UserDetailResponseV1 DETAIL_RESPONSE_V_1 =
            new UserDetailResponseV1(
                    1L,
                    "John Doe",
                    "john@example.com",
                    "(11) 99999-9999",
                    LocalDate.of(1990, 1, 1),
                    UserRole.USER,
                    true
            );

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private CreateUser createUser;

    @MockitoBean
    private GetUserById getUserById;

    @MockitoBean
    private GetAllUsers getAllUsers;

    @MockitoBean
    private UpdateUser updateUser;

    @MockitoBean
    private DeactivateUser deactivateUser;

    @MockitoBean
    private ActivateUser activateUser;

    @MockitoBean
    private TokenService tokenService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @BeforeEach
    void setUpAuthentication() {
        var authenticationUser = UserTestBuilder.aUser().withId(1L).withRole(UserRole.USER).build();
        lenient().when(tokenService.isTokenValid(BEARER_TOKEN)).thenReturn(true);
        lenient().when(tokenService.extractEmail(BEARER_TOKEN)).thenReturn(authenticationUser.getEmail());
        lenient().when(userDetailsService.loadUserByUsername(authenticationUser.getEmail()))
                .thenReturn(new AuthenticateUser(authenticationUser));
    }

    @Test
    void shouldCreateUserAndReturn201() {
        when(createUser.execute(any(CreateUserRequestV1.class))).thenReturn(DETAIL_RESPONSE_V_1);

        assertThat(mvc.post().uri("/api/v2/users")
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "firstName": "John",
                            "lastName": "Doe",
                            "email": "john@example.com",
                            "password": "Password@123",
                            "phone": "(11) 99999-9999",
                            "birthDate": "1990-01-01"
                        }
                        """))
                .hasStatus(201)
                .bodyJson()
                .hasPathSatisfying("$.firstName", firstName -> assertThat(firstName).isEqualTo("John"))
                .hasPathSatisfying("$.lastName", lastName -> assertThat(lastName).isEqualTo("Doe"))
                .hasPathSatisfying("$.email", email -> assertThat(email).isEqualTo("john@example.com"))
                .hasPathSatisfying("$._links.self.href", href -> assertThat(href).asString().contains("/api/v2/users/1"))
                .hasPathSatisfying("$._links.deactivate.href", href -> assertThat(href).asString().contains("/api/v2/users/1"))
                .hasPathSatisfying("$._links.activate.href", href -> assertThat(href).asString().contains("/api/v2/users/1/activate"));
    }

    @Test
    void shouldReturn400WhenRequestIsInvalid() {
        when(createUser.execute(any(CreateUserRequestV1.class))).thenThrow(new DomainException("Name is required"));

        assertThat(mvc.post().uri("/api/v2/users")
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "firstName": "",
                            "lastName": "",
                            "email": "john@example.com",
                            "birthDate": "1990-01-01"
                        }
                        """))
                .hasStatus(400);
    }

    @Test
    void shouldReturn409WhenEmailAlreadyExists() {
        when(createUser.execute(any(CreateUserRequestV1.class))).thenThrow(new DataIntegrityViolationException("duplicate key"));

        assertThat(mvc.post().uri("/api/v2/users")
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "firstName": "John",
                            "lastName": "Doe",
                            "email": "john@example.com",
                            "password": "Password@123",
                            "phone": "(11) 99999-9999",
                            "birthDate": "1990-01-01"
                        }
                        """))
                .hasStatus(409);
    }

    @Test
    void shouldReturn400WhenRequestBodyIsMalformed() {
        assertThat(mvc.post().uri("/api/v2/users")
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content("invalid json"))
                .hasStatus(400);
    }

    @Test
    void shouldReturn405WhenMethodNotAllowed() {
        assertThat(mvc.patch().uri("/api/v2/users")
                .header("Authorization", "Bearer " + BEARER_TOKEN))
                .hasStatus(405);
    }

    @Test
    void shouldFindUserByIdAndSplitNameIntoFirstAndLast() {
        when(getUserById.execute(1L)).thenReturn(DETAIL_RESPONSE_V_1);

        assertThat(mvc.get().uri("/api/v2/users/1")
                .header("Authorization", "Bearer " + BEARER_TOKEN))
                .hasStatus(200)
                .bodyJson()
                .hasPathSatisfying("$.firstName", firstName -> assertThat(firstName).isEqualTo("John"))
                .hasPathSatisfying("$.lastName", lastName -> assertThat(lastName).isEqualTo("Doe"));
    }

    @Test
    void shouldReturn404WhenUserToFindDoesNotExists() {
        when(getUserById.execute(99L)).thenThrow(new UserNotFoundException("User not found"));

        assertThat(mvc.get().uri("/api/v2/users/99")
                .header("Authorization", "Bearer " + BEARER_TOKEN))
                .hasStatus(404);
    }

    @Test
    void shouldFindAllUsersAndReturn200() {
        var summary = new UserSummaryResponseV1(
                1L,
                "John Doe",
                "john@example.com",
                UserRole.USER,
                true
        );
        when(getAllUsers.execute(any())).thenReturn(new PageResult<>(List.of(summary), 0, 10, 1));

        assertThat(mvc.get().uri("/api/v2/users")
                .header("Authorization", "Bearer " + BEARER_TOKEN))
                .hasStatus(200);
    }

    @Test
    void shouldUpdateUserAndReturn200() {
        when(updateUser.execute(eq(1L), any(UpdateUserRequestV1.class))).thenReturn(DETAIL_RESPONSE_V_1);

        assertThat(mvc.put().uri("/api/v2/users/1")
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "firstName": "John",
                            "lastName": "Doe",
                            "email": "john@example.com",
                            "phone": "(11) 99999-9999",
                            "birthDate": "1990-01-01"
                        }
                        """))
                .hasStatus(200)
                .bodyJson()
                .hasPathSatisfying("$.firstName", firstName -> assertThat(firstName).isEqualTo("John"));
    }

    @Test
    void shouldReturn404WhenUpdatingNonExistingUser() {
        when(updateUser.execute(eq(99L), any(UpdateUserRequestV1.class)))
                .thenThrow(new UserNotFoundException("User not found"));

        assertThat(mvc.put().uri("/api/v2/users/99")
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "firstName": "John",
                            "lastName": "Doe",
                            "email": "john@example.com",
                            "phone": "(11) 99999-9999",
                            "birthDate": "1990-01-01"
                        }
                        """))
                .hasStatus(404);
    }

    @Test
    void shouldDeactivateUserAndReturn204() {
        assertThat(mvc.delete().uri("/api/v2/users/1")
                .header("Authorization", "Bearer " + BEARER_TOKEN))
                .hasStatus(204);
    }

    @Test
    void shouldReturn404WhenDeactivatingNonExistingUser() {
        doThrow(new UserNotFoundException("User not found")).when(deactivateUser).execute(99L);

        assertThat(mvc.delete().uri("/api/v2/users/99")
                .header("Authorization", "Bearer " + BEARER_TOKEN))
                .hasStatus(404);
    }

    @Test
    void shouldActivateUserAndReturn200() {
        when(activateUser.execute(1L)).thenReturn(DETAIL_RESPONSE_V_1);

        assertThat(mvc.patch().uri("/api/v2/users/1/activate")
                .header("Authorization", "Bearer " + BEARER_TOKEN))
                .hasStatus(200)
                .bodyJson()
                .hasPathSatisfying("$.firstName", firstName -> assertThat(firstName).isEqualTo("John"));
    }
}
