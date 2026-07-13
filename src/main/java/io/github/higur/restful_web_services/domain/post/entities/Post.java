package io.github.higur.restful_web_services.domain.post.entities;

import io.github.higur.restful_web_services.domain.post.enums.PostStatus;
import io.github.higur.restful_web_services.domain.user.entities.User;

import java.time.LocalDateTime;

public class Post {
    private final Long id;
    private final String content;
    private final LocalDateTime createdAt;
    private final PostStatus status;
    private final User author;

    private Post(Long id, String content, LocalDateTime createdAt, PostStatus status, User author) {
        this.id = id;
        this.content = content;
        this.createdAt = createdAt;
        this.status = status;
        this.author = author;
    }

    public static Post create(String content, User author) {
        return new Post(
                null,
                content,
                LocalDateTime.now(),
                PostStatus.ACTIVE,
                author
        );
    }

    public static Post reconstitute(Long id, String content, LocalDateTime createdAt, PostStatus status, User author) {
        return new Post(id, content, createdAt, status, author);
    }

    public Post activate() {
        return new Post(id, content, createdAt, PostStatus.ACTIVE, author);
    }

    public Post deactivate() {
        return new Post(id, content, createdAt, PostStatus.INACTIVE, author);
    }

    public boolean belongsTo(Long userId) {
        return this.author.getId().equals(userId);
    }

    public Long getId() {
        return id;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public PostStatus getStatus() {
        return status;
    }

    public User getAuthor() {
        return author;
    }
}
