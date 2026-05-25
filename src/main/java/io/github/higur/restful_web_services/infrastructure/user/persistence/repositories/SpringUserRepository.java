package io.github.higur.restful_web_services.infrastructure.user.persistence.repositories;

import io.github.higur.restful_web_services.infrastructure.user.persistence.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringUserRepository extends JpaRepository<UserEntity, Long> {
}
