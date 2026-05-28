package net.proselyte.transactional.application;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import net.proselyte.transactional.config.TransactionLoggingConfig;
import net.proselyte.transactional.domain.AuditEvent;
import net.proselyte.transactional.metrics.TransactionMetrics;
import net.proselyte.transactional.repository.AuditEventRepository;

@Service
public class RequiresNewAuditService {

    private static final Logger log = LoggerFactory.getLogger(RequiresNewAuditService.class);

    private final AuditEventRepository auditEventRepository;
    private final TransactionMetrics metrics;

    public RequiresNewAuditService(AuditEventRepository auditEventRepository, TransactionMetrics metrics) {
        this.auditEventRepository = auditEventRepository;
        this.metrics = metrics;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void writeAuditRequiresNew(UUID orderId, String eventType) {
        log.atInfo()
            .addKeyValue("scenario", "requires-new")
            .addKeyValue("requiresNewStarted", true)
            .addKeyValue("transactionActive", TransactionLoggingConfig.txActive())
            .addKeyValue("orderId", orderId)
            .log("REQUIRES_NEW audit transaction started");
        try {
            auditEventRepository.save(new AuditEvent("Order", orderId, eventType, "{}"));
            metrics.requiresNew("success");
        }
        catch (RuntimeException ex) {
            metrics.requiresNew("error");
            throw ex;
        }
    }
}
