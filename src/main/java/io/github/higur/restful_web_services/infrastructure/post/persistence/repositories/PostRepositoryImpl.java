package io.github.higur.restful_web_services.infrastructure.post.persistence.repositories;

import io.github.higur.restful_web_services.domain.post.entities.Post;
import io.github.higur.restful_web_services.domain.post.enums.PostStatus;
import io.github.higur.restful_web_services.domain.post.repositories.PostRepository;
import io.github.higur.restful_web_services.domain.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.domain.shared.pagination.PageResult;
import io.github.higur.restful_web_services.infrastructure.post.persistence.mappers.PostEntityMapper;
import io.github.higur.restful_web_services.infrastructure.user.persistence.repositories.SpringUserRepository;

import java.util.Optional;

public class PostRepositoryImpl implements PostRepository {

    private final SpringPostRepository springPostRepository;
    private final SpringUserRepository springUserRepository;

    public PostRepositoryImpl(SpringPostRepository springPostRepository, SpringUserRepository springUserRepository) {
        this.springPostRepository = springPostRepository;
        this.springUserRepository = springUserRepository;
    }

    @Override
    public Post save(Post post) {
        var authorEntity = springUserRepository.findById(post.getAuthor().getId())
                .orElseThrow(() -> new RuntimeException("Author not found"));

        var entity = PostEntityMapper.toEntity(post, authorEntity);
        return PostEntityMapper.toDomain(springPostRepository.save(entity));
    }

    @Override
    public Optional<Post> findById(Long id) {
        return springPostRepository.findById(id).map(PostEntityMapper::toDomain);
    }

    @Override
    public PageResult<Post> findAll(PageRequest pageRequest) {
        var pageable = org.springframework.data.domain.PageRequest.of(pageRequest.getPage(), pageRequest.getSize());
        var page = springPostRepository.findAllByStatusOrderByCreatedAtDesc(PostStatus.ACTIVE, pageable);
        var content = page.getContent().stream()
                .map(PostEntityMapper::toDomain)
                .toList();
        return new PageResult<>(content, pageRequest.getPage(), pageRequest.getSize(), page.getTotalElements());
    }

    @Override
    public PageResult<Post> findByAuthorId(Long authorId, PageRequest pageRequest) {
        var pageable = org.springframework.data.domain.PageRequest.of(
          pageRequest.getPage(), pageRequest.getSize()
        );
        var page = springPostRepository.findByAuthorIdAndStatusOrderByCreatedAtDesc(authorId, PostStatus.ACTIVE, pageable);
        var content = page.getContent().stream()
                .map(PostEntityMapper::toDomain)
                .toList();
        return new PageResult<>(content, pageRequest.getPage(), page.getSize(), page.getTotalElements());
    }
}
