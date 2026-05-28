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
import net.proselyte.transactional.dto.CreateOrderResponse;
import net.proselyte.transactional.external.PaymentClient;
import net.proselyte.transactional.external.PaymentResponse;
import net.proselyte.transactional.metrics.TransactionMetrics;
import net.proselyte.transactional.repository.AuditEventRepository;
import net.proselyte.transactional.repository.OrderRepository;
import net.proselyte.transactional.repository.PaymentAttemptRepository;

@Service
public class BadTransactionalOrderService {

    private static final Logger log = LoggerFactory.getLogger(BadTransactionalOrderService.class);

    private final OrderRepository orderRepository;
    private final PaymentAttemptRepository paymentAttemptRepository;
    private final AuditEventRepository auditEventRepository;
    private final PaymentClient paymentClient;
    private final TransactionMetrics metrics;

    public BadTransactionalOrderService(OrderRepository orderRepository,
            PaymentAttemptRepository paymentAttemptRepository,
            AuditEventRepository auditEventRepository,
            PaymentClient paymentClient,
            TransactionMetrics metrics) {
        this.orderRepository = orderRepository;
        this.paymentAttemptRepository = paymentAttemptRepository;
        this.auditEventRepository = auditEventRepository;
        this.paymentClient = paymentClient;
        this.metrics = metrics;
    }

    @Transactional
    public CreateOrderResponse createOrderBad(CreateOrderRequest request) {
        Timer.Sample sample = metrics.start();
        metrics.enterTransaction();
        String scenario = "bad-http-inside-transaction";
        String outcome = "success";
        try {
            Order order = orderRepository.save(Order.newOrder(request.customerId(), request.amount()));
            auditEventRepository.save(new AuditEvent("Order", order.getId(), "ORDER_CREATED", "{}"));
            log.atInfo()
                .addKeyValue("scenario", scenario)
                .addKeyValue("orderId", order.getId())
                .addKeyValue("transactionActive", TransactionLoggingConfig.txActive())
                .log("Payment call will run inside transaction");

            // DEMO ONLY: intentionally keeps the JDBC transaction and connection open during remote I/O.
            PaymentResponse payment = paymentClient.charge(scenario, order.getOrderNumber(), request.amount());
            order.markPaid(payment.externalPaymentId());
            paymentAttemptRepository.save(new PaymentAttempt(order.getId(), payment.externalPaymentId(),
                    payment.status(), "{}", "{\"status\":\"%s\"}".formatted(payment.status())));
            return CreateOrderResponse.from(order);
        }
        catch (RuntimeException ex) {
            outcome = "error";
            throw ex;
        }
        finally {
            metrics.recordTransaction(sample, scenario, outcome);
            metrics.exitTransaction();
        }
    }

    @Transactional
    public CreateOrderResponse createOrderWithRequiresNewAudit(CreateOrderRequest request,
            RequiresNewAuditService auditService) {
        Timer.Sample sample = metrics.start();
        metrics.enterTransaction();
        String scenario = "requires-new-audit";
        String outcome = "success";
        try {
            Order order = orderRepository.save(Order.newOrder(request.customerId(), request.amount()));
            log.atInfo()
                .addKeyValue("scenario", scenario)
                .addKeyValue("outerTxActive", TransactionLoggingConfig.txActive())
                .addKeyValue("orderId", order.getId())
                .log("Outer transaction created order");
            auditService.writeAuditRequiresNew(order.getId(), "ORDER_CREATED");

            // DEMO ONLY: makes REQUIRES_NEW pool pressure visible under load.
            PaymentResponse payment = paymentClient.charge(scenario, order.getOrderNumber(), request.amount());
            order.markPaid(payment.externalPaymentId());
            paymentAttemptRepository.save(new PaymentAttempt(order.getId(), payment.externalPaymentId(),
                    payment.status(), "{}", "{\"status\":\"%s\"}".formatted(payment.status())));
            return CreateOrderResponse.from(order);
        }
        catch (RuntimeException ex) {
            outcome = "error";
            throw ex;
        }
        finally {
            metrics.recordTransaction(sample, scenario, outcome);
            metrics.exitTransaction();
        }
    }
}
