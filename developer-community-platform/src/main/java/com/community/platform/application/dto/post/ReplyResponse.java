package com.community.platform.application.dto.post;

import com.community.platform.domain.model.post.Reply;

import java.time.OffsetDateTime;

public record ReplyResponse(
        Long id,
        String content,
        String authorEmail,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static ReplyResponse from(Reply reply) {
        return new ReplyResponse(reply.getId(), reply.getContent(), reply.getAuthor().getEmail(),
                reply.getCreatedAt(), reply.getUpdatedAt());
    }
}
