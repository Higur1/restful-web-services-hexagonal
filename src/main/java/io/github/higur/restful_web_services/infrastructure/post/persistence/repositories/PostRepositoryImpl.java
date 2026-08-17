package io.github.higur.restful_web_services.infrastructure.post.persistence.repositories;

import io.github.higur.restful_web_services.domain.post.entities.Post;
import io.github.higur.restful_web_services.domain.post.enums.PostStatus;
import io.github.higur.restful_web_services.domain.post.repositories.PostRepository;
import io.github.higur.restful_web_services.domain.shared.exceptions.UserNotFoundException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.domain.shared.pagination.PageResult;
import io.github.higur.restful_web_services.infrastructure.post.persistence.mappers.PostEntityMapper;
import io.github.higur.restful_web_services.infrastructure.user.persistence.repositories.SpringUserRepository;

import java.util.Optional;

public class PostRepositoryImpl implements PostRepository {

    private final SpringPostRepository springPostRepository;
    private final SpringUserRepository springUserRepository;
    private final MessageResolver messageResolver;

    public PostRepositoryImpl(SpringPostRepository springPostRepository, SpringUserRepository springUserRepository, MessageResolver messageResolver) {
        this.springPostRepository = springPostRepository;
        this.springUserRepository = springUserRepository;
        this.messageResolver = messageResolver;
    }

    @Override
    public Post save(Post post) {
        var authorId = post.getAuthor().getId();
        var authorEntity = springUserRepository.findById(authorId)
                .orElseThrow(() -> new UserNotFoundException(messageResolver.resolve("user.not.found", authorId)));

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
