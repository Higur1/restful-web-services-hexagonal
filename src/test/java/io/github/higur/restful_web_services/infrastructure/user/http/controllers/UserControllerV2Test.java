package io.github.higur.restful_web_services.infrastructure.user.http.controllers;

import io.github.higur.restful_web_services.application.user.dtos.request.CreateUserRequestV1;
import io.github.higur.restful_web_services.application.user.dtos.response.UserDetailResponseV1;
import io.github.higur.restful_web_services.application.user.usecases.*;
import io.github.higur.restful_web_services.domain.shared.exceptions.DomainException;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.infrastructure.shared.http.handlers.GlobalExceptionHandler;
import io.github.higur.restful_web_services.infrastructure.user.http.assemblers.UserModelAssemblerV2;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest(UserControllerV2.class)
@Import({GlobalExceptionHandler.class, UserModelAssemblerV2.class})
public class UserControllerV2Test {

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

    @Test
    void shouldCreateUserAndReturn201() {
        var v1Response = new UserDetailResponseV1(1L, "John Doe", "john@example.com", "(11) 99999-9999", LocalDate.of(1990, 1, 1), UserRole.USER, true);

        when(createUser.execute(any(CreateUserRequestV1.class))).thenReturn(v1Response);

        assertThat(mvc.post().uri("/api/v2/users")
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

        assertThat(mvc.post().uri("/api/v2/users").contentType(MediaType.APPLICATION_JSON).content("""
                    {
                        "firstName": "",
                        "lastName": "",
                        "email": "john@example.com",
                        "birthDate": "1990-01-01"
                    }
                """)).hasStatus(400);
    }

    @Test
    void shouldReturn409WhenEmailAlreadyExists() {
        when(createUser.execute(any(CreateUserRequestV1.class))).thenThrow(new DataIntegrityViolationException("duplicate key"));

        assertThat(mvc.post().uri("/api/v2/users").contentType(MediaType.APPLICATION_JSON).content("""
                {
                     "firstName": "John",
                     "lastName": "Doe",
                     "email": "john@example.com",
                     "password": "Password@123",
                     "phone": "(11) 99999-9999",
                     "birthDate": "1990-01-01"
                }
                """)).hasStatus(409);
    }

    @Test
    void shouldReturn400WhenRequestBodyIsMalformed() {
        assertThat(mvc.post().uri("/api/v2/users").contentType(MediaType.APPLICATION_JSON).content("invalid json")).hasStatus(400);
    }

    @Test
    void shouldReturn405WhenMethodNotAllowed() {
        assertThat(mvc.patch().uri("/api/v2/users")).hasStatus(405);
    }
}
