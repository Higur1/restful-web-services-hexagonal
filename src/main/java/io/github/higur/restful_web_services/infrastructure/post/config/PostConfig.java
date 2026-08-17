package io.github.higur.restful_web_services.infrastructure.post.config;

import io.github.higur.restful_web_services.application.post.usecases.*;
import io.github.higur.restful_web_services.domain.post.repositories.PostRepository;
import io.github.higur.restful_web_services.domain.post.validators.PostValidator;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.infrastructure.post.http.assemblers.PostModelAssemblerV1;
import io.github.higur.restful_web_services.infrastructure.post.persistence.repositories.PostRepositoryImpl;
import io.github.higur.restful_web_services.infrastructure.post.persistence.repositories.SpringPostRepository;
import io.github.higur.restful_web_services.infrastructure.user.persistence.repositories.SpringUserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PostConfig {

    @Bean
    public PostValidator postValidator(MessageResolver messageResolver) {
        return new PostValidator(messageResolver);
    }

    @Bean
    public CreatePost createPost(
            PostRepository postRepository,
            UserRepository userRepository,
            PostValidator postValidator,
            MessageResolver messageResolver) {
        return new CreatePost(postRepository, userRepository, postValidator, messageResolver);
    }

    @Bean
    public GetFeed getFeed(PostRepository postRepository) {
        return new GetFeed(postRepository);
    }

    @Bean
    public GetPostById getPostById(
            PostRepository postRepository,
            MessageResolver messageResolver) {
        return new GetPostById(postRepository, messageResolver);
    }

    @Bean
    public GetPostsByUser getPostsByUser(PostRepository postRepository) {
        return new GetPostsByUser(postRepository);
    }

    @Bean
    public ActivatePost activatePost(
            PostRepository postRepository,
            MessageResolver messageResolver) {
        return new ActivatePost(postRepository, messageResolver);
    }

    @Bean
    public DeactivatePost deactivatePost(PostRepository postRepository, MessageResolver messageResolver) {
        return new DeactivatePost(postRepository, messageResolver);
    }

    @Bean
    public PostRepository postRepository(
            SpringPostRepository springPostRepository,
            SpringUserRepository springUserRepository,
            MessageResolver messageResolver
    ) {
        return new PostRepositoryImpl(springPostRepository, springUserRepository, messageResolver);
    }

    @Bean
    public PostModelAssemblerV1 postModelAssemblerV1() {
        return new PostModelAssemblerV1();
    }
}
