package net.proselyte.transactional.application;

import java.util.LinkedHashMap;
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
        LinkedHashMap<String, Object> details = new LinkedHashMap<>();
        details.put("persisted", after > before);
        details.put("exception", exceptionType == null ? "none" : exceptionType);
        details.put("innerTxActive", inner.wasLastTransactionActive());
        details.put("before", before);
        details.put("after", after);
        return ScenarioResponse.ok("self-invocation-fixed", TransactionLoggingConfig.txActive(), details);
    }
}
