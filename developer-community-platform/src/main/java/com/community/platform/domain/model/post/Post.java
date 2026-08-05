package com.community.platform.domain.model.post;

import com.community.platform.domain.model.user.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "posts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
/** Aggregate root for a publication, its tags, replies, and lifecycle status. */
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PostStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @ManyToMany
    @JoinTable(name = "post_tags",
            joinColumns = @JoinColumn(name = "post_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<Tag> tags = new HashSet<>();

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reply> replies = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    /** Creates a published post and copies the normalized tag set into the aggregate. */
    public Post(String title, String content, User author, Set<Tag> tags) {
        this.title = title.trim();
        this.content = content.trim();
        this.author = author;
        this.status = PostStatus.PUBLISHED;
        this.tags.addAll(tags);
    }

    /** Replaces editable content while preserving identity, author, and lifecycle history. */
    public void update(String title, String content, Set<Tag> tags) {
        this.title = title.trim();
        this.content = content.trim();
        this.tags.clear();
        this.tags.addAll(tags);
    }

    /** Performs a soft-delete transition so historical content remains auditable. */
    public void archive() {
        this.status = PostStatus.ARCHIVED;
    }

    @PrePersist
    /** Initializes timestamps when the post enters persistence. */
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    /** Updates modification metadata after a content or status change. */
    void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
