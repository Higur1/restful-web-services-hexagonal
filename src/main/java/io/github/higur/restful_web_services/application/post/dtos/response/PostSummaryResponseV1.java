package io.github.higur.restful_web_services.application.post.dtos.response;

import java.time.LocalDateTime;

public record PostSummaryResponseV1(
        Long id,
        String content,
        LocalDateTime createdAt,
        Long authorId,
        String authorName
) {
}
