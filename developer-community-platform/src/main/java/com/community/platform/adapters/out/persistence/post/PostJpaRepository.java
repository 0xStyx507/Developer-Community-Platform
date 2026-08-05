package com.community.platform.adapters.out.persistence.post;

import com.community.platform.domain.model.post.Post;
import com.community.platform.domain.model.post.PostStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostJpaRepository extends JpaRepository<Post, Long> {

    /** Searches published content while keeping optional filters PostgreSQL-safe. */
    @Query("""
            select distinct p from Post p
            left join p.tags t
            where p.status = :status
              and (:query = '' or lower(p.title) like lower(concat('%', :query, '%'))
                   or lower(p.content) like lower(concat('%', :query, '%')))
              and (:tag = '' or lower(t.name) = lower(:tag))
            """)
    Page<Post> search(@Param("query") String query,
                      @Param("tag") String tag,
                      @Param("status") PostStatus status,
                      Pageable pageable);
}
