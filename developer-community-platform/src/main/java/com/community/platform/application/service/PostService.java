package com.community.platform.application.service;

import com.community.platform.adapters.out.persistence.post.PostJpaRepository;
import com.community.platform.adapters.out.persistence.post.TagJpaRepository;
import com.community.platform.adapters.in.web.error.NotFoundException;
import com.community.platform.application.dto.post.CreatePostRequest;
import com.community.platform.application.dto.post.PostResponse;
import com.community.platform.application.dto.post.UpdatePostRequest;
import com.community.platform.application.strategy.PostAccessStrategy;
import com.community.platform.domain.model.post.Post;
import com.community.platform.domain.model.post.PostStatus;
import com.community.platform.domain.model.post.Tag;
import com.community.platform.domain.model.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
/** Implements publication use cases while keeping authorization in a replaceable strategy. */
public class PostService {

    private final PostJpaRepository postRepository;
    private final TagJpaRepository tagRepository;
    private final AuditService auditService;
    private final PostAccessStrategy postAccessStrategy;

    @Transactional
    /** Creates a published post owned by the authenticated user. */
    public PostResponse create(CreatePostRequest request, User author) {
        Post post = postRepository.save(new Post(request.title(), request.content(), author, resolveTags(request.tags())));
        auditService.record(author, "POST_CREATED", "POST", post.getId().toString(), null);
        return PostResponse.from(post);
    }

    @Transactional(readOnly = true)
    /** Searches only published posts and normalizes optional filters for PostgreSQL queries. */
    public Page<PostResponse> search(String query, String tag, Pageable pageable) {
        String normalizedQuery = query == null || query.isBlank() ? "" : query.trim();
        String normalizedTag = tag == null || tag.isBlank() ? "" : tag.trim().toLowerCase();
        return postRepository.search(normalizedQuery, normalizedTag, PostStatus.PUBLISHED, pageable)
                .map(PostResponse::from);
    }

    @Transactional(readOnly = true)
    /** Loads one post and translates the domain entity into the public response DTO. */
    public PostResponse get(Long id) {
        return PostResponse.from(find(id));
    }

    @Transactional
    /** Updates a post after the access strategy confirms ownership or moderation privileges. */
    public PostResponse update(Long id, UpdatePostRequest request, User actor) {
        Post post = find(id);
        postAccessStrategy.assertCanManage(post, actor);
        post.update(request.title(), request.content(), resolveTags(request.tags()));
        auditService.record(actor, "POST_UPDATED", "POST", id.toString(), null);
        return PostResponse.from(post);
    }

    @Transactional
    /** Archives a post instead of deleting it, preserving auditability and referential integrity. */
    public void archive(Long id, User actor) {
        Post post = find(id);
        postAccessStrategy.assertCanManage(post, actor);
        post.archive();
        auditService.record(actor, "POST_ARCHIVED", "POST", id.toString(), null);
    }

    private Post find(Long id) {
        return postRepository.findById(id).orElseThrow(() -> new NotFoundException("Post not found"));
    }

    /** Resolves existing tags and creates only the normalized names that do not exist yet. */
    private Set<Tag> resolveTags(Set<String> requestedNames) {
        Set<String> names = requestedNames.stream()
                .map(String::trim)
                .map(String::toLowerCase)
                .collect(Collectors.toCollection(HashSet::new));
        Map<String, Tag> resolved = new HashMap<>();
        tagRepository.findAllByNameInIgnoreCase(names).forEach(tag -> resolved.put(tag.getName(), tag));
        names.forEach(name -> resolved.computeIfAbsent(name, value -> tagRepository.save(new Tag(value))));
        return new HashSet<>(resolved.values());
    }
}
