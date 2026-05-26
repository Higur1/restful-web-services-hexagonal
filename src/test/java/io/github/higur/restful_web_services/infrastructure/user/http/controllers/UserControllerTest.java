package io.github.higur.restful_web_services.infrastructure.user.http.controllers;

import io.github.higur.restful_web_services.application.user.dtos.request.CreateUserRequest;
import io.github.higur.restful_web_services.application.user.dtos.response.UserResponse;
import io.github.higur.restful_web_services.application.user.usecases.*;
import io.github.higur.restful_web_services.domain.user.shared.exceptions.DomainException;
import io.github.higur.restful_web_services.infrastructure.shared.http.dtos.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest(UserController.class)
@Import(GlobalExceptionHandler.class)
class UserControllerTest {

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
    private DeleteUser deleteUser;

    @Test
    void shouldCreateUserAndReturn201() {
        var response = new UserResponse(1L, "John Doe", "john@example.com", LocalDate.of(1990, 1, 1));

        when(createUser.execute(any(CreateUserRequest.class))).thenReturn(response);

        assertThat(mvc.post().uri("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "John Doe",
                        "email": "john@example.com",
                        "birthDate": "1990-01-01"
                    }
                    """))
                .hasStatus(201)
                .hasHeader("Location", "http://localhost/users/1")
                .bodyJson()
                .hasPathSatisfying("$.id", id -> assertThat(id).isEqualTo(1))
                .hasPathSatisfying("$.name", name -> assertThat(name).isEqualTo("John Doe"))
                .hasPathSatisfying("$.email", email -> assertThat(email).isEqualTo("john@example.com"));
    }

    @Test
    void shouldReturn400WhenRequestIsInvalid() {
        when(createUser.execute(any(CreateUserRequest.class)))
                .thenThrow(new DomainException("Name is required"));

        assertThat(mvc.post().uri("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "",
                            "email": "john@example.com",
                            "birthDate": "1990-01-01"
                        }
                        """))
                .hasStatus(400);
    }
}