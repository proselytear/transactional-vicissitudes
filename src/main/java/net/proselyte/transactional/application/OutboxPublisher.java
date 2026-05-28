package net.proselyte.transactional.application;

import java.util.List;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import net.proselyte.transactional.domain.OutboxMessage;
import net.proselyte.transactional.domain.OutboxStatus;
import net.proselyte.transactional.external.PaymentClient;
import net.proselyte.transactional.metrics.TransactionMetrics;
import net.proselyte.transactional.repository.OutboxMessageRepository;

@Component
@ConditionalOnProperty(name = "demo.outbox.enabled", havingValue = "true", matchIfMissing = true)
public class OutboxPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxMessageRepository outboxMessageRepository;
    private final PaymentClient paymentClient;
    private final ObservationRegistry observationRegistry;
    private final TransactionMetrics metrics;
    private final TransactionTemplate transactionTemplate;

    public OutboxPublisher(OutboxMessageRepository outboxMessageRepository, PaymentClient paymentClient,
            ObservationRegistry observationRegistry, TransactionMetrics metrics, TransactionTemplate transactionTemplate) {
        this.outboxMessageRepository = outboxMessageRepository;
        this.paymentClient = paymentClient;
        this.observationRegistry = observationRegistry;
        this.metrics = metrics;
        this.transactionTemplate = transactionTemplate;
    }

    @Scheduled(fixedDelayString = "${demo.outbox.poll-delay:1000}")
    public void publishOutbox() {
        long pending = countPending();
        metrics.setOutboxPending(pending);
        if (pending == 0) {
            return;
        }
        Observation.createNotStarted("demo.outbox.publish", observationRegistry)
            .lowCardinalityKeyValue("scenario", "outbox")
            .observe(() -> publishPending());
        metrics.setOutboxPending(countPending());
    }

    private void publishPending() {
        List<OutboxMessage> messages = loadPendingBatch();
        for (OutboxMessage message : messages) {
            try {
                paymentClient.charge("outbox-publisher", "outbox-" + message.getAggregateId(),
                        java.math.BigDecimal.ONE);
                markPublished(message);
                metrics.outboxPublishAttempt("success");
                log.atInfo()
                    .addKeyValue("scenario", "outbox")
                    .addKeyValue("outboxMessageId", message.getId())
                    .log("Published outbox message");
            }
            catch (RuntimeException ex) {
                recordFailedAttempt(message);
                metrics.outboxPublishAttempt("error");
                log.atWarn()
                    .addKeyValue("scenario", "outbox")
                    .addKeyValue("outboxMessageId", message.getId())
                    .addKeyValue("retryable", true)
                    .setCause(ex)
                    .log("Outbox publish failed; message remains pending for retry");
            }
        }
    }

    private long countPending() {
        Long pending = transactionTemplate.execute(status -> outboxMessageRepository.countByStatus(OutboxStatus.PENDING));
        return pending == null ? 0 : pending;
    }

    private List<OutboxMessage> loadPendingBatch() {
        return transactionTemplate.execute(status ->
                outboxMessageRepository.findTop20ByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING));
    }

    private void markPublished(OutboxMessage message) {
        transactionTemplate.executeWithoutResult(status -> outboxMessageRepository.findById(message.getId())
            .ifPresent(OutboxMessage::markPublished));
    }

    private void recordFailedAttempt(OutboxMessage message) {
        transactionTemplate.executeWithoutResult(status -> outboxMessageRepository.findById(message.getId())
            .ifPresent(OutboxMessage::recordFailedAttempt));
    }
}
