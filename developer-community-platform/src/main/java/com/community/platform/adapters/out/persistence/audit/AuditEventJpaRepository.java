package com.community.platform.adapters.out.persistence.audit;

import com.community.platform.domain.model.audit.AuditEvent;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditEventJpaRepository extends JpaRepository<AuditEvent, Long> {
}
