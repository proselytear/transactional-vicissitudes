package net.proselyte.transactional.application;

import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.proselyte.transactional.config.TransactionLoggingConfig;
import net.proselyte.transactional.domain.AuditEvent;
import net.proselyte.transactional.domain.Order;
import net.proselyte.transactional.domain.PaymentAttempt;
import net.proselyte.transactional.dto.CreateOrderRequest;
import net.proselyte.transactional.metrics.TransactionMetrics;
import net.proselyte.transactional.repository.AuditEventRepository;
import net.proselyte.transactional.repository.OrderRepository;
import net.proselyte.transactional.repository.PaymentAttemptRepository;

@Service
public class GoodTransactionalOrderService {

    private static final Logger log = LoggerFactory.getLogger(GoodTransactionalOrderService.class);

    private final OrderRepository orderRepository;
    private final PaymentAttemptRepository paymentAttemptRepository;
    private final AuditEventRepository auditEventRepository;
    private final TransactionMetrics metrics;

    public GoodTransactionalOrderService(OrderRepository orderRepository,
            PaymentAttemptRepository paymentAttemptRepository,
            AuditEventRepository auditEventRepository,
            TransactionMetrics metrics) {
        this.orderRepository = orderRepository;
        this.paymentAttemptRepository = paymentAttemptRepository;
        this.auditEventRepository = auditEventRepository;
        this.metrics = metrics;
    }

    @Transactional
    public Order createOrderInShortTransaction(CreateOrderRequest request) {
        Timer.Sample sample = metrics.start();
        metrics.enterTransaction();
        try {
            Order order = orderRepository.save(Order.newOrder(request.customerId(), request.amount()));
            auditEventRepository.save(new AuditEvent("Order", order.getId(), "ORDER_CREATED", "{}"));
            log.atInfo()
                .addKeyValue("scenario", "good-short-transaction")
                .addKeyValue("orderId", order.getId())
                .addKeyValue("transactionActive", TransactionLoggingConfig.txActive())
                .log("Created order in short transaction");
            return order;
        }
        finally {
            metrics.recordTransaction(sample, "good-short-transaction", "created");
            metrics.exitTransaction();
        }
    }

    @Transactional
    public Order markPaidInShortTransaction(java.util.UUID orderId, String paymentExternalId) {
        Timer.Sample sample = metrics.start();
        metrics.enterTransaction();
        try {
            Order order = orderRepository.findByIdForUpdate(orderId).orElseThrow();
            order.markPaid(paymentExternalId);
            paymentAttemptRepository.save(new PaymentAttempt(order.getId(), paymentExternalId, "APPROVED", "{}",
                    "{\"status\":\"APPROVED\"}"));
            log.atInfo()
                .addKeyValue("scenario", "good-short-transaction")
                .addKeyValue("orderId", order.getId())
                .addKeyValue("transactionActive", TransactionLoggingConfig.txActive())
                .log("Marked order paid in short transaction");
            return order;
        }
        finally {
            metrics.recordTransaction(sample, "good-short-transaction", "paid");
            metrics.exitTransaction();
        }
    }
}
