package net.proselyte.transactional.application;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Service;

import net.proselyte.transactional.domain.Customer;
import net.proselyte.transactional.domain.Order;
import net.proselyte.transactional.dto.CreateOrderRequest;
import net.proselyte.transactional.dto.CreateOrderResponse;
import net.proselyte.transactional.external.PaymentClient;
import net.proselyte.transactional.external.PaymentResponse;
import net.proselyte.transactional.metrics.ScenarioObservationService;
import net.proselyte.transactional.repository.CustomerRepository;

@Service
public class OrderFacade {

    private final BadTransactionalOrderService badService;
    private final GoodTransactionalOrderService goodService;
    private final RequiresNewAuditService requiresNewAuditService;
    private final OutboxOrderService outboxOrderService;
    private final PaymentClient paymentClient;
    private final CustomerRepository customerRepository;
    private final ScenarioObservationService observationService;

    public OrderFacade(BadTransactionalOrderService badService, GoodTransactionalOrderService goodService,
            RequiresNewAuditService requiresNewAuditService, OutboxOrderService outboxOrderService,
            PaymentClient paymentClient, CustomerRepository customerRepository,
            ScenarioObservationService observationService) {
        this.badService = badService;
        this.goodService = goodService;
        this.requiresNewAuditService = requiresNewAuditService;
        this.outboxOrderService = outboxOrderService;
        this.paymentClient = paymentClient;
        this.customerRepository = customerRepository;
        this.observationService = observationService;
    }

    public CreateOrderResponse createBad(CreateOrderRequest request) {
        return observationService.observe("bad-http-inside-transaction",
                () -> badService.createOrderBad(normalize(request)));
    }

    public CreateOrderResponse createGood(CreateOrderRequest request) {
        return observationService.observe("good-short-transaction", () -> {
            CreateOrderRequest normalized = normalize(request);
            Order order = goodService.createOrderInShortTransaction(normalized);
            PaymentResponse payment = paymentClient.charge("good-short-transaction", order.getOrderNumber(),
                    normalized.amount());
            Order paid = goodService.markPaidInShortTransaction(order.getId(), payment.externalPaymentId());
            return CreateOrderResponse.from(paid);
        });
    }

    public CreateOrderResponse createRequiresNewAudit(CreateOrderRequest request) {
        return observationService.observe("requires-new-audit",
                () -> badService.createOrderWithRequiresNewAudit(normalize(request), requiresNewAuditService));
    }

    public CreateOrderResponse createOutbox(CreateOrderRequest request) {
        return observationService.observe("outbox", () -> outboxOrderService.createOrderWithOutbox(normalize(request)));
    }

    public CreateOrderResponse createAfterCommit(CreateOrderRequest request) {
        return observationService.observe("after-commit",
                () -> outboxOrderService.createOrderWithAfterCommit(normalize(request)));
    }

    private CreateOrderRequest normalize(CreateOrderRequest request) {
        UUID customerId = request.customerId();
        if (customerId == null) {
            customerId = customerRepository.findAll().stream()
                .findFirst()
                .map(Customer::getId)
                .orElseThrow(() -> new IllegalStateException("Seed demo data first"));
        }
        BigDecimal amount = request.amount() == null ? new BigDecimal("42.00") : request.amount();
        return new CreateOrderRequest(customerId, amount);
    }
}
