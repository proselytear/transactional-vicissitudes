package net.proselyte.transactional.application;

import java.math.BigDecimal;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.proselyte.transactional.config.TransactionLoggingConfig;
import net.proselyte.transactional.domain.Order;
import net.proselyte.transactional.repository.OrderRepository;

@Service
public class InnerTransactionalService {

    private static final Logger log = LoggerFactory.getLogger(InnerTransactionalService.class);

    private final OrderRepository orderRepository;
    private volatile boolean lastTransactionActive;

    public InnerTransactionalService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public void innerTransactional(UUID customerId) {
        this.lastTransactionActive = TransactionLoggingConfig.txActive();
        log.atInfo()
            .addKeyValue("selfInvocation", "fixed")
            .addKeyValue("transactionActive", this.lastTransactionActive)
            .log("Inner transactional method called through Spring bean");
        orderRepository.save(Order.newOrder(customerId, new BigDecimal("23.42")));
        throw new IllegalStateException("Rollback expected");
    }

    public boolean wasLastTransactionActive() {
        return lastTransactionActive;
    }
}
