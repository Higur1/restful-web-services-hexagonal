package io.github.higur.restful_web_services.application.post.dtos.response;

import io.github.higur.restful_web_services.domain.post.enums.PostStatus;

import java.time.LocalDateTime;

public record PostDetailResponseV1(
        Long id,
        String content,
        LocalDateTime createdAt,
        PostStatus status,
        Long authorId,
        String authorName
) {
}
