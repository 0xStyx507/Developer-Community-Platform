package com.community.platform.application.service;

import com.community.platform.adapters.out.persistence.post.PostJpaRepository;
import com.community.platform.adapters.out.persistence.post.ReplyJpaRepository;
import com.community.platform.adapters.in.web.error.ForbiddenException;
import com.community.platform.adapters.in.web.error.NotFoundException;
import com.community.platform.application.dto.post.CreateReplyRequest;
import com.community.platform.application.dto.post.ReplyResponse;
import com.community.platform.domain.model.post.Post;
import com.community.platform.domain.model.post.PostStatus;
import com.community.platform.domain.model.post.Reply;
import com.community.platform.domain.model.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
/** Handles reply creation and prevents interaction with archived publications. */
public class ReplyService {

    private final PostJpaRepository postRepository;
    private final ReplyJpaRepository replyRepository;
    private final AuditService auditService;

    @Transactional
    /** Adds a reply using the authenticated identity as its author. */
    public ReplyResponse create(Long postId, CreateReplyRequest request, User author) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new NotFoundException("Post not found"));
        if (post.getStatus() == PostStatus.ARCHIVED) {
            throw new ForbiddenException("Archived posts cannot receive replies");
        }
        Reply reply = replyRepository.save(new Reply(request.content(), post, author));
        auditService.record(author, "REPLY_CREATED", "REPLY", reply.getId().toString(), postId.toString());
        return ReplyResponse.from(reply);
    }
}
