package com.community.platform.adapters.out.persistence.post;

import com.community.platform.domain.model.post.Reply;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReplyJpaRepository extends JpaRepository<Reply, Long> {
}
