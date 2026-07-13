package io.github.higur.restful_web_services.domain.post.repositories;

import io.github.higur.restful_web_services.domain.post.entities.Post;
import io.github.higur.restful_web_services.domain.shared.pagination.PageResult;
import io.github.higur.restful_web_services.domain.shared.pagination.PageRequest;

import java.util.Optional;

public interface PostRepository {
    Post save(Post post);

    Optional<Post> findById(Long id);

    PageResult<Post> findAll(PageRequest pageRequest);

    PageResult<Post> findByAuthorId(Long authorId, PageRequest pageRequest);
}
