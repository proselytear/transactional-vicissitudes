package net.proselyte.transactional.application;

import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

import net.proselyte.transactional.config.TransactionLoggingConfig;
import net.proselyte.transactional.dto.ScenarioResponse;
import net.proselyte.transactional.repository.OrderRepository;

@Service
public class SelfInvocationFixedFacade {

    private final InnerTransactionalService inner;
    private final OrderRepository orderRepository;

    public SelfInvocationFixedFacade(InnerTransactionalService inner, OrderRepository orderRepository) {
        this.inner = inner;
        this.orderRepository = orderRepository;
    }

    public ScenarioResponse outer(UUID customerId) {
        long before = orderRepository.count();
        String exceptionType = null;
        try {
            inner.innerTransactional(customerId);
        }
        catch (RuntimeException ex) {
            exceptionType = ex.getClass().getSimpleName();
        }
        long after = orderRepository.count();
        return ScenarioResponse.ok("self-invocation-fixed", TransactionLoggingConfig.txActive(),
                Map.of("persisted", after > before, "exception", exceptionType, "innerTxActive",
                        inner.wasLastTransactionActive(), "before", before, "after", after));
    }
}
