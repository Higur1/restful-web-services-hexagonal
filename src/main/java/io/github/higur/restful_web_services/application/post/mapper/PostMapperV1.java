package io.github.higur.restful_web_services.application.post.mapper;

import io.github.higur.restful_web_services.application.post.dtos.response.PostDetailResponseV1;
import io.github.higur.restful_web_services.application.post.dtos.response.PostSummaryResponseV1;
import io.github.higur.restful_web_services.domain.post.entities.Post;

public class PostMapperV1 {
    public static PostDetailResponseV1 toDetailResponse(Post post) {
        return new PostDetailResponseV1(
                post.getId(),
                post.getContent(),
                post.getCreatedAt(),
                post.getStatus(),
                post.getAuthor().getId(),
                post.getAuthor().getName()
        );
    }

    public static PostSummaryResponseV1 toSummaryResponse(Post post) {
        return new PostSummaryResponseV1(
                post.getId(),
                post.getContent(),
                post.getCreatedAt(),
                post.getAuthor().getId(),
                post.getAuthor().getName()
        );
    }
}
