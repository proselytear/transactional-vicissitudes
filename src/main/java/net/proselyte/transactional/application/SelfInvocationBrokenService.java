package net.proselyte.transactional.application;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.proselyte.transactional.config.TransactionLoggingConfig;
import net.proselyte.transactional.domain.Order;
import net.proselyte.transactional.dto.ScenarioResponse;
import net.proselyte.transactional.repository.OrderRepository;

@Service
public class SelfInvocationBrokenService {

    private static final Logger log = LoggerFactory.getLogger(SelfInvocationBrokenService.class);

    private final OrderRepository orderRepository;

    public SelfInvocationBrokenService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public ScenarioResponse outer(UUID customerId) {
        long before = orderRepository.count();
        boolean txActiveBeforeCall = TransactionLoggingConfig.txActive();
        String exceptionType = null;
        try {
            innerTransactional(customerId);
        }
        catch (RuntimeException ex) {
            exceptionType = ex.getClass().getSimpleName();
        }
        long after = orderRepository.count();
        boolean persisted = after > before;
        LinkedHashMap<String, Object> details = new LinkedHashMap<>();
        details.put("persisted", persisted);
        details.put("exception", exceptionType == null ? "none" : exceptionType);
        details.put("before", before);
        details.put("after", after);
        return ScenarioResponse.ok("self-invocation-broken", txActiveBeforeCall, details);
    }

    @Transactional
    public void innerTransactional(UUID customerId) {
        boolean txActive = TransactionLoggingConfig.txActive();
        log.atInfo()
            .addKeyValue("selfInvocation", "broken")
            .addKeyValue("transactionActive", txActive)
            .log("Inner transactional method called through this");
        orderRepository.save(Order.newOrder(customerId, new BigDecimal("13.37")));
        throw new IllegalStateException("Expected rollback, but proxy was bypassed");
    }
}
