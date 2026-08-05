package com.community.platform.application.strategy;

import com.community.platform.domain.model.post.Post;
import com.community.platform.domain.model.user.User;

/** Abstraction for publication-management policies that may evolve independently. */
public interface PostAccessStrategy {

    /** Throws when the actor is not allowed to manage the supplied post. */
    void assertCanManage(Post post, User actor);
}
