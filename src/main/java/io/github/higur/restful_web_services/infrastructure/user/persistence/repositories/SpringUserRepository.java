package io.github.higur.restful_web_services.infrastructure.user.persistence.repositories;

import io.github.higur.restful_web_services.infrastructure.user.persistence.entities.UserEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface SpringUserRepository extends JpaRepository<UserEntity, Long> {

    @Modifying
    @Transactional
    @Query("UPDATE UserEntity u SET u.activate = false WHERE u.id = :id")
    void deactivate(Long id);

    @Modifying
    @Transactional
    @Query("UPDATE UserEntity u SET u.activate = true WHERE u.id = :id")
    void activate(Long id);
}
