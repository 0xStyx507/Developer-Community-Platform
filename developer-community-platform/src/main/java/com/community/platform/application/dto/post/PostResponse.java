package com.community.platform.application.dto.post;

import com.community.platform.domain.model.post.Post;
import com.community.platform.domain.model.post.PostStatus;
import com.community.platform.domain.model.post.Reply;
import com.community.platform.domain.model.post.Tag;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

public record PostResponse(
        Long id,
        String title,
        String content,
        PostStatus status,
        String authorEmail,
        Set<String> tags,
        List<ReplyResponse> replies,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static PostResponse from(Post post) {
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getStatus(),
                post.getAuthor().getEmail(),
                post.getTags().stream().map(Tag::getName).collect(java.util.stream.Collectors.toUnmodifiableSet()),
                post.getReplies().stream().map(ReplyResponse::from).toList(),
                post.getCreatedAt(),
                post.getUpdatedAt());
    }
}
