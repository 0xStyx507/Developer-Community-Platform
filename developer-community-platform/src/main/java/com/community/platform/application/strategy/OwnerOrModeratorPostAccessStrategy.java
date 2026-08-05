package com.community.platform.application.strategy;

import com.community.platform.adapters.in.web.error.ForbiddenException;
import com.community.platform.domain.model.post.Post;
import com.community.platform.domain.model.user.User;
import com.community.platform.domain.model.user.UserRole;
import org.springframework.stereotype.Component;

@Component
/** Default policy: only the owner or a moderator/admin may manage a publication. */
public class OwnerOrModeratorPostAccessStrategy implements PostAccessStrategy {

    @Override
    /** Enforces server-side ownership; client-supplied identifiers are never trusted. */
    public void assertCanManage(Post post, User actor) {
        boolean owner = post.getAuthor().getId().equals(actor.getId());
        boolean moderator = actor.getRole() == UserRole.MODERATOR || actor.getRole() == UserRole.ADMIN;
        if (!owner && !moderator) {
            throw new ForbiddenException("You cannot modify this post");
        }
    }
}
