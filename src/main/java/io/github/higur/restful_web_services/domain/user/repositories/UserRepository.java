package io.github.higur.restful_web_services.domain.user.repositories;

import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.domain.user.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.domain.user.shared.pagination.PageResult;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(Long id);
    PageResult<User> findAll(PageRequest pageRequest);
    void deleteById(Long id);
}
