package io.github.higur.restful_web_services.domain.repositories;

import io.github.higur.restful_web_services.domain.entities.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(Long id);
    List<User> findAll();
    void deleteById(Long id);
}
