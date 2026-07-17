package io.github.higur.restful_web_services.application.post.usecases;

import io.github.higur.restful_web_services.application.post.dtos.request.CreatePostRequestV1;
import io.github.higur.restful_web_services.application.post.dtos.response.PostDetailResponseV1;
import io.github.higur.restful_web_services.application.post.mapper.PostMapperV1;
import io.github.higur.restful_web_services.domain.post.entities.Post;
import io.github.higur.restful_web_services.domain.post.repositories.PostRepository;
import io.github.higur.restful_web_services.domain.post.validators.PostValidator;
import io.github.higur.restful_web_services.domain.shared.exceptions.DomainException;
import io.github.higur.restful_web_services.domain.shared.exceptions.UserNotFoundException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;

public class CreatePost {
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final PostValidator postValidator;
    private final MessageResolver messageResolver;

    public CreatePost(PostRepository postRepository, UserRepository userRepository, PostValidator postValidator, MessageResolver messageResolver) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.postValidator = postValidator;
        this.messageResolver = messageResolver;
    }

    public PostDetailResponseV1 execute(Long requestId, CreatePostRequestV1 request) {
        postValidator.validate(request.content());
        var author = userRepository.findById(requestId).orElseThrow(() -> new UserNotFoundException(messageResolver.resolve("user.not.found", requestId)));
        var post = Post.create(request.content(), author);
        return PostMapperV1.toDetailResponse(postRepository.save(post));
    }
}
