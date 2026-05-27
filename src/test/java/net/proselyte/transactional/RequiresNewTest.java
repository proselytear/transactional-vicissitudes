package net.proselyte.transactional;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import net.proselyte.transactional.application.RequiresNewFailureService;
import net.proselyte.transactional.repository.AuditEventRepository;

class RequiresNewTest extends AbstractIntegrationTest {

    @Autowired
    RequiresNewFailureService requiresNewFailureService;

    @Autowired
    AuditEventRepository auditEventRepository;

    @Test
    void requiresNewAuditCanCommitEvenWhenOuterTransactionRollsBack() {
        try {
            requiresNewFailureService.writeAuditThenFailOuterTransaction(customerId);
        }
        catch (IllegalStateException ignored) {
            // Expected in this demo: outer transaction rolls back after REQUIRES_NEW commits.
        }

        assertThat(auditEventRepository.count()).isEqualTo(1);
    }
}
