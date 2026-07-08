package io.github.higur.restful_web_services.infrastructure.user.persistence.repositories;

import io.github.higur.restful_web_services.infrastructure.user.persistence.entities.UserEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface SpringUserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByEmail(String email);

    Page<UserEntity> findAllByActiveTrue(Pageable pageable);
}
