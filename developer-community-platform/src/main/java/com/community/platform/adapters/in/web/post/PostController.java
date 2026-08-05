package com.community.platform.adapters.in.web.post;

import com.community.platform.application.dto.post.CreatePostRequest;
import com.community.platform.application.dto.post.CreateReplyRequest;
import com.community.platform.application.dto.post.PostResponse;
import com.community.platform.application.dto.post.ReplyResponse;
import com.community.platform.application.dto.post.UpdatePostRequest;
import com.community.platform.application.service.PostService;
import com.community.platform.application.service.ReplyService;
import com.community.platform.domain.model.user.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/posts")
@RequiredArgsConstructor
/** HTTP adapter that translates post and reply requests into application use cases. */
public class PostController {

    private final PostService postService;
    private final ReplyService replyService;

    @GetMapping
    /** Exposes only published posts and delegates filtering and pagination to the service. */
    public Page<PostResponse> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String tag,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return postService.search(query, tag, pageable);
    }

    @GetMapping("/{id}")
    /** Returns one post as a DTO instead of exposing its JPA entity. */
    public PostResponse get(@PathVariable Long id) {
        return postService.get(id);
    }

    @PostMapping
    /** Uses the authenticated principal as the post owner. */
    public ResponseEntity<PostResponse> create(@Valid @RequestBody CreatePostRequest request,
                                               @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(postService.create(request, user));
    }

    @PutMapping("/{id}")
    /** Delegates ownership or moderation checks before changing the post. */
    public PostResponse update(@PathVariable Long id,
                               @Valid @RequestBody UpdatePostRequest request,
                               @AuthenticationPrincipal User user) {
        return postService.update(id, request, user);
    }

    @DeleteMapping("/{id}")
    /** Archives rather than physically deletes content. */
    public ResponseEntity<Void> archive(@PathVariable Long id, @AuthenticationPrincipal User user) {
        postService.archive(id, user);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/replies")
    /** Adds a reply using the authenticated principal as its author. */
    public ResponseEntity<ReplyResponse> reply(@PathVariable Long id,
                                               @Valid @RequestBody CreateReplyRequest request,
                                               @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(replyService.create(id, request, user));
    }
}
