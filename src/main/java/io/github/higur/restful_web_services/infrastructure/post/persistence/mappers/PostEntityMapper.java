package io.github.higur.restful_web_services.infrastructure.post.persistence.mappers;

import io.github.higur.restful_web_services.domain.post.entities.Post;
import io.github.higur.restful_web_services.infrastructure.post.persistence.entities.PostEntity;
import io.github.higur.restful_web_services.infrastructure.user.persistence.entities.UserEntity;
import io.github.higur.restful_web_services.infrastructure.user.persistence.mappers.UserEntityMapper;

public class PostEntityMapper {

    public static PostEntity toEntity(Post post, UserEntity authorEntity) {
        return new PostEntity(
                post.getId(),
                post.getContent(),
                post.getCreatedAt(),
                post.getStatus(),
                authorEntity
        );
    }

    public static Post toDomain(PostEntity entity) {
        var author = UserEntityMapper.toDomain(entity.getAuthor());
        return Post.reconstitute(
                entity.getId(),
                entity.getContent(),
                entity.getCreatedAt(),
                entity.getStatus(),
                author
        );
    }
}
