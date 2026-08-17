package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.domain.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.domain.shared.pagination.PageResult;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.testsupport.builders.UserTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetAllUsersTest {

    @Mock
    private UserRepository repository;

    @Mock
    private GetAllUsers getAllUsers;

    @BeforeEach
    void setUp() {
        getAllUsers = new GetAllUsers(repository);
    }

    @Test
    void givenUsersInRepository_whenExecute_thenReturnsMappedSummaryContent() {
        var user = UserTestBuilder.aUser().withId(1L).withName("Carlos").build();
        var pageRequest = new PageRequest(0, 10);
        when(repository.findAll(pageRequest)).thenReturn(new PageResult<>(List.of(user), 0, 10, 1));

        var result = getAllUsers.execute(pageRequest);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().getFirst().id()).isEqualTo(1L);
        assertThat(result.getContent().getFirst().name()).isEqualTo("Carlos");
    }

    @Test
    void givenRepositoryPageMetadata_whenExecute_thenPropagatesPageAndSizeFromRequest() {
        var pageRequest = new PageRequest(2, 5);
        when(repository.findAll(pageRequest)).thenReturn(new PageResult<>(List.of(), 2, 5, 0));

        var result = getAllUsers.execute(pageRequest);

        assertThat(result.getPage()).isEqualTo(2);
        assertThat(result.getSize()).isEqualTo(5);
    }

    @Test
    void givenRepositoryTotalElements_whenExecute_thenPropagatesTotalElements() {
        var pageRequest = new PageRequest(0, 10);
        when(repository.findAll(pageRequest)).thenReturn(new PageResult<>(List.of(), 0, 10, 42));

        var result = getAllUsers.execute(pageRequest);

        assertThat(result.getTotalElements()).isEqualTo(42);
    }

    @Test
    void givenEmptyRepository_whenExecute_thenReturnsEmptyContent() {
        var pageRequest = new PageRequest(0, 10);
        when(repository.findAll(pageRequest)).thenReturn(new PageResult<>(List.of(), 0, 10, 0));

        var result = getAllUsers.execute(pageRequest);

        assertThat(result.getContent()).isEmpty();
    }
}
