package com.community.platform.adapters.out.persistence.post;

import com.community.platform.domain.model.post.Tag;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TagJpaRepository extends JpaRepository<Tag, Long> {

    Optional<Tag> findByNameIgnoreCase(String name);

    List<Tag> findAllByNameInIgnoreCase(Collection<String> names);
}
