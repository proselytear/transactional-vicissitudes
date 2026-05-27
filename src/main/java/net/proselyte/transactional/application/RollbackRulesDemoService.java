package net.proselyte.transactional.application;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.proselyte.transactional.domain.Order;
import net.proselyte.transactional.metrics.TransactionMetrics;
import net.proselyte.transactional.repository.OrderRepository;

@Service
public class RollbackRulesDemoService {

    private final OrderRepository orderRepository;
    private final TransactionMetrics metrics;

    public RollbackRulesDemoService(OrderRepository orderRepository, TransactionMetrics metrics) {
        this.orderRepository = orderRepository;
        this.metrics = metrics;
    }

    @Transactional
    public void runtimeExceptionRollback(UUID customerId) {
        orderRepository.save(Order.newOrder(customerId, new BigDecimal("10.00")));
        metrics.rollbackEvent("IllegalStateException", true);
        throw new IllegalStateException("rollback expected");
    }

    @Transactional
    public void checkedExceptionNoRollbackByDefault(UUID customerId) throws IOException {
        orderRepository.save(Order.newOrder(customerId, new BigDecimal("11.00")));
        metrics.rollbackEvent("IOException", false);
        throw new IOException("commit by default for checked exception");
    }

    @Transactional(rollbackFor = Exception.class)
    public void checkedExceptionRollbackFor(UUID customerId) throws IOException {
        orderRepository.save(Order.newOrder(customerId, new BigDecimal("12.00")));
        metrics.rollbackEvent("IOException", true);
        throw new IOException("rollback expected");
    }
}
