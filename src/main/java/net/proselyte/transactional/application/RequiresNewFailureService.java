package net.proselyte.transactional.application;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RequiresNewFailureService {

    private final RequiresNewAuditService requiresNewAuditService;

    public RequiresNewFailureService(RequiresNewAuditService requiresNewAuditService) {
        this.requiresNewAuditService = requiresNewAuditService;
    }

    @Transactional
    public void writeAuditThenFailOuterTransaction(UUID aggregateId) {
        requiresNewAuditService.writeAuditRequiresNew(aggregateId, "OUTER_FAILS_AFTER_AUDIT");
        throw new IllegalStateException("outer transaction rollback");
    }
}
