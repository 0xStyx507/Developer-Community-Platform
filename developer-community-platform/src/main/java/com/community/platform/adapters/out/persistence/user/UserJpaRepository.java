package com.community.platform.adapters.out.persistence.user;

import com.community.platform.domain.model.user.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserJpaRepository extends JpaRepository<User, Long> {

    /** Finds the identity used by login and JWT subject resolution. */
    @Query("select u from User u where u.email = :email")
    Optional<User> findByEmail(@Param("email") String email);

    /** Uses the database uniqueness domain to avoid loading a full user for registration checks. */
    @Query(value = "select exists (select 1 from users where email = :email)", nativeQuery = true)
    boolean existsByEmail(@Param("email") String email);
}
