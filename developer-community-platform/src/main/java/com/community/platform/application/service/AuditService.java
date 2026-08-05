package com.community.platform.application.service;

import com.community.platform.adapters.out.persistence.audit.AuditEventJpaRepository;
import com.community.platform.domain.model.audit.AuditEvent;
import com.community.platform.domain.model.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
/** Persists security and domain events without exposing audit storage to controllers. */
public class AuditService {

    private final AuditEventJpaRepository auditEventRepository;

    @Transactional
    /** Records the actor and resource involved in an operation for traceability. */
    public void record(User actor, String action, String resourceType, String resourceId, String details) {
        auditEventRepository.save(new AuditEvent(actor, action, resourceType, resourceId, details));
    }
}
