package com.community.platform.application.service;

import com.community.platform.adapters.in.web.error.ForbiddenException;
import com.community.platform.adapters.out.persistence.post.PostJpaRepository;
import com.community.platform.adapters.out.persistence.post.TagJpaRepository;
import com.community.platform.application.dto.post.UpdatePostRequest;
import com.community.platform.application.strategy.OwnerOrModeratorPostAccessStrategy;
import com.community.platform.domain.model.post.Post;
import com.community.platform.domain.model.post.PostStatus;
import com.community.platform.domain.model.post.Tag;
import com.community.platform.domain.model.user.User;
import com.community.platform.domain.model.user.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/** Exercises editing and archival through the service with the real ownership policy. */
class PostAuthorizationTest {

    private static final long POST_ID = 100L;
    private static final long OWNER_ID = 21L;
    private static final UpdatePostRequest EDIT =
            new UpdatePostRequest("Updated title", "Updated content", Set.of("updated"));

    private final PostJpaRepository posts = mock(PostJpaRepository.class);
    private final TagJpaRepository tags = mock(TagJpaRepository.class);
    private final AuditService audit = mock(AuditService.class);
    private final PostService service =
            new PostService(posts, tags, audit, new OwnerOrModeratorPostAccessStrategy());
    private Post original;

    @BeforeEach
    void loadPublication() {
        original = new Post("Original title", "Original content", user(OWNER_ID, UserRole.USER),
                Set.of(new Tag("original")));
        ReflectionTestUtils.setField(original, "id", POST_ID);
        when(posts.findById(POST_ID)).thenReturn(Optional.of(original));
    }

    @Test
    void rejectsEditsFromAnotherMemberBeforeChangingContentOrTags() {
        User otherMember = user(22L, UserRole.USER);

        ForbiddenException denial = assertThrows(ForbiddenException.class,
                () -> service.update(POST_ID, EDIT, otherMember));

        assertEquals(HttpStatus.FORBIDDEN, denial.status());
        assertEquals("Original title", original.getTitle());
        assertEquals("Original content", original.getContent());
        assertEquals(List.of("original"), original.getTags().stream().map(Tag::getName).toList());
        assertEquals(PostStatus.PUBLISHED, original.getStatus());
        verify(posts).findById(POST_ID);
        verifyNoMoreInteractions(posts);
        verifyNoInteractions(tags, audit);
    }

    @Test
    void rejectsArchivalFromAnotherMemberWithoutChangingStatusOrAuditingSuccess() {
        User otherMember = user(22L, UserRole.USER);

        ForbiddenException denial = assertThrows(ForbiddenException.class,
                () -> service.archive(POST_ID, otherMember));

        assertEquals(HttpStatus.FORBIDDEN, denial.status());
        assertEquals(PostStatus.PUBLISHED, original.getStatus());
        verify(posts).findById(POST_ID);
        verifyNoMoreInteractions(posts);
        verifyNoInteractions(tags, audit);
    }

    @ParameterizedTest
    @CsvSource({"21, USER", "22, MODERATOR", "23, ADMIN"})
    void permitsAuthorizedEditsWithoutChangingOwnership(long actorId, UserRole role) {
        User actor = user(actorId, role);
        when(tags.findAllByNameInIgnoreCase(Set.of("updated"))).thenReturn(List.of(new Tag("updated")));

        var response = service.update(POST_ID, EDIT, actor);

        assertEquals("Updated title", response.title());
        assertEquals("Updated content", response.content());
        assertEquals(Set.of("updated"), response.tags());
        assertEquals(OWNER_ID, original.getAuthor().getId());
        verify(audit).record(actor, "POST_UPDATED", "POST", String.valueOf(POST_ID), null);
    }

    @ParameterizedTest
    @CsvSource({"21, USER", "22, MODERATOR", "23, ADMIN"})
    void permitsAuthorizedArchivalAndRecordsActor(long actorId, UserRole role) {
        User actor = user(actorId, role);

        service.archive(POST_ID, actor);

        assertEquals(PostStatus.ARCHIVED, original.getStatus());
        assertEquals(OWNER_ID, original.getAuthor().getId());
        verify(audit).record(actor, "POST_ARCHIVED", "POST", String.valueOf(POST_ID), null);
    }

    private static User user(long id, UserRole role) {
        User user = new User("member-" + id + "@example.invalid", "unused-test-hash", role);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }
}
