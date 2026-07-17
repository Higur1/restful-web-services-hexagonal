package io.github.higur.restful_web_services.application.post.usecases;

import io.github.higur.restful_web_services.domain.post.repositories.PostRepository;
import io.github.higur.restful_web_services.domain.shared.exceptions.DomainException;
import io.github.higur.restful_web_services.domain.shared.exceptions.ForbiddenException;
import io.github.higur.restful_web_services.domain.shared.exceptions.PostNotFoundException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;

public class DeactivatePost {
    private final PostRepository postRepository;
    private final MessageResolver messageResolver;

    public DeactivatePost(PostRepository postRepository, MessageResolver messageResolver) {
        this.postRepository = postRepository;
        this.messageResolver = messageResolver;
    }

    public void execute(Long postId, Long requesterId, boolean canDeactivateAnyPost) {
        var post = postRepository.findById(postId).orElseThrow(() -> new PostNotFoundException(messageResolver.resolve("post.not.found", postId)));
        if (!canDeactivateAnyPost && !post.belongsTo(requesterId)) {
            throw new ForbiddenException(messageResolver.resolve("post.deactivate.forbidden"));
        }
        var deactivate = post.deactivate();
        postRepository.save(deactivate);
    }
}
