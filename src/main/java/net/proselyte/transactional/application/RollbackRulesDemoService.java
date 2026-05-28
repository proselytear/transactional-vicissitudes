package net.proselyte.transactional.application;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.proselyte.transactional.domain.Order;
import net.proselyte.transactional.metrics.TransactionMetrics;
import net.proselyte.transactional.repository.OrderRepository;

@Service
public class RollbackRulesDemoService {

    private static final Logger log = LoggerFactory.getLogger(RollbackRulesDemoService.class);

    private final OrderRepository orderRepository;
    private final TransactionMetrics metrics;

    public RollbackRulesDemoService(OrderRepository orderRepository, TransactionMetrics metrics) {
        this.orderRepository = orderRepository;
        this.metrics = metrics;
    }

    @Transactional
    public void runtimeExceptionRollback(UUID customerId) {
        orderRepository.saveAndFlush(Order.newOrder(customerId, new BigDecimal("10.00")));
        metrics.rollbackEvent("IllegalStateException", true);
        log.atInfo()
            .addKeyValue("scenario", "rollback-runtime-exception")
            .addKeyValue("exceptionType", "IllegalStateException")
            .addKeyValue("rollback", true)
            .log("Runtime exception will mark transaction rollback-only");
        throw new IllegalStateException("rollback expected");
    }

    @Transactional
    public void checkedExceptionNoRollbackByDefault(UUID customerId) throws IOException {
        orderRepository.save(Order.newOrder(customerId, new BigDecimal("11.00")));
        metrics.rollbackEvent("IOException", false);
        log.atInfo()
            .addKeyValue("scenario", "rollback-checked-exception")
            .addKeyValue("exceptionType", "IOException")
            .addKeyValue("rollback", false)
            .log("Checked exception commits by default");
        throw new IOException("commit by default for checked exception");
    }

    @Transactional(rollbackFor = Exception.class)
    public void checkedExceptionRollbackFor(UUID customerId) throws IOException {
        orderRepository.save(Order.newOrder(customerId, new BigDecimal("12.00")));
        metrics.rollbackEvent("IOException", true);
        log.atInfo()
            .addKeyValue("scenario", "rollback-checked-exception-rollback-for")
            .addKeyValue("exceptionType", "IOException")
            .addKeyValue("rollback", true)
            .log("rollbackFor makes checked exception roll back");
        throw new IOException("rollback expected");
    }
}
