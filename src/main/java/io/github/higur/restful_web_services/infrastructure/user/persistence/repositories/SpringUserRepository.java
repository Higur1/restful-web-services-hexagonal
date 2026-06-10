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

    @Modifying
    @Transactional
    @Query("UPDATE UserEntity u SET u.active = false WHERE u.id = :id")
    void deactivate(Long id);

    @Modifying
    @Transactional
    @Query("UPDATE UserEntity u SET u.active = true WHERE u.id = :id")
    void activate(Long id);

    Optional<UserEntity> findByEmail(String email);

    Page<UserEntity> findAllByActiveTrue(Pageable pageable);
}
