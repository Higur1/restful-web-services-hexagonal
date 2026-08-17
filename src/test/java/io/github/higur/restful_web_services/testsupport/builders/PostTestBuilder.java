package io.github.higur.restful_web_services.testsupport.builders;

import io.github.higur.restful_web_services.domain.post.entities.Post;
import io.github.higur.restful_web_services.domain.post.enums.PostStatus;
import io.github.higur.restful_web_services.domain.user.entities.User;

import java.time.LocalDateTime;

public class PostTestBuilder {

    private Long id = 1L;
    private String content = "Hello, world!";
    private LocalDateTime createdAt = LocalDateTime.of(2024, 1, 1, 12, 0);
    private PostStatus status = PostStatus.ACTIVE;
    private User author = UserTestBuilder.aUser().build();

    private PostTestBuilder(){}

    public static PostTestBuilder aPost(){
        return new PostTestBuilder();
    }

    public PostTestBuilder withId(Long id){
        this.id = id;
        return this;
    }

    public PostTestBuilder withContent(String content){
        this.content = content;
        return this;
    }

    public PostTestBuilder withCreatedAt(LocalDateTime createdAt){
        this.createdAt = createdAt;
        return this;
    }

    public PostTestBuilder withStatus(PostStatus status){
        this.status = status;
        return this;
    }

    public PostTestBuilder withAuthor(User author){
        this.author = author;
        return this;
    }

    public Post build(){
        return Post.reconstitute(
                id,
                content,
                createdAt,
                status,
                author
        );
    }
}
