package io.github.higur.restful_web_services.infrastructure.post.persistence.repositories;

import io.github.higur.restful_web_services.domain.post.enums.PostStatus;
import io.github.higur.restful_web_services.infrastructure.post.persistence.entities.PostEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringPostRepository extends JpaRepository<PostEntity, Long> {

    Page<PostEntity> findAllByStatusOrderByCreatedAtDesc(PostStatus status, Pageable pageable);

    Page<PostEntity> findByAuthorIdAndStatusOrderByCreatedAtDesc(Long authorId, PostStatus status, Pageable pageable);
}
