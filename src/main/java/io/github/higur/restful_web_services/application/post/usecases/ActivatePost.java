package io.github.higur.restful_web_services.application.post.usecases;

import io.github.higur.restful_web_services.domain.post.repositories.PostRepository;
import io.github.higur.restful_web_services.domain.shared.exceptions.DomainException;
import io.github.higur.restful_web_services.domain.shared.exceptions.ForbiddenException;
import io.github.higur.restful_web_services.domain.shared.exceptions.PostNotFoundException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;

public class ActivatePost {
    private final PostRepository postRepository;
    private final MessageResolver messageResolver;

    public ActivatePost(PostRepository postRepository, MessageResolver messageResolver) {
        this.postRepository = postRepository;
        this.messageResolver = messageResolver;
    }

    public void execute(Long postId, Long requesterId, boolean canActivatePost){
        var post = postRepository.findById(postId).orElseThrow(() -> new PostNotFoundException(messageResolver.resolve("post.not.found", postId)));
        if(!canActivatePost && !post.belongsTo(requesterId)){
            throw new ForbiddenException(messageResolver.resolve("post.activate.forbidden"));
        }
        var activated = post.activate();
        postRepository.save(activated);
    }
}
