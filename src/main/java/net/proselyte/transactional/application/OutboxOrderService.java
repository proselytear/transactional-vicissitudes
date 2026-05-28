package net.proselyte.transactional.application;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import net.proselyte.transactional.config.TransactionLoggingConfig;
import net.proselyte.transactional.domain.Order;
import net.proselyte.transactional.domain.OutboxMessage;
import net.proselyte.transactional.dto.CreateOrderRequest;
import net.proselyte.transactional.dto.CreateOrderResponse;
import net.proselyte.transactional.external.PaymentClient;
import net.proselyte.transactional.repository.OrderRepository;
import net.proselyte.transactional.repository.OutboxMessageRepository;

@Service
public class OutboxOrderService {

    private static final Logger log = LoggerFactory.getLogger(OutboxOrderService.class);

    private final OrderRepository orderRepository;
    private final OutboxMessageRepository outboxMessageRepository;
    private final PaymentClient paymentClient;

    public OutboxOrderService(OrderRepository orderRepository, OutboxMessageRepository outboxMessageRepository,
            PaymentClient paymentClient) {
        this.orderRepository = orderRepository;
        this.outboxMessageRepository = outboxMessageRepository;
        this.paymentClient = paymentClient;
    }

    @Transactional
    public CreateOrderResponse createOrderWithAfterCommit(CreateOrderRequest request) {
        Order order = orderRepository.save(Order.newOrder(request.customerId(), request.amount()));
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                log.atInfo()
                    .addKeyValue("scenario", "after-commit")
                    .addKeyValue("orderId", order.getId())
                    .addKeyValue("transactionActive", TransactionLoggingConfig.txActive())
                    .log("afterCommit side effect started");
                try {
                    paymentClient.charge("after-commit", order.getOrderNumber(), request.amount());
                }
                catch (RuntimeException ex) {
                    log.atWarn()
                        .addKeyValue("scenario", "after-commit")
                        .addKeyValue("orderId", order.getId())
                        .setCause(ex)
                        .log("afterCommit side effect failed after the database commit");
                }
            }
        });
        return CreateOrderResponse.from(order);
    }

    @Transactional
    public CreateOrderResponse createOrderWithOutbox(CreateOrderRequest request) {
        Order order = orderRepository.save(Order.newOrder(request.customerId(), request.amount()));
        outboxMessageRepository.save(OutboxMessage.orderCreated(order));
        log.atInfo()
            .addKeyValue("scenario", "outbox")
            .addKeyValue("orderId", order.getId())
            .addKeyValue("outbox", true)
            .log("Created order and outbox message atomically");
        return CreateOrderResponse.from(order);
    }
}
