package net.proselyte.transactional.application;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.proselyte.transactional.config.TransactionLoggingConfig;
import net.proselyte.transactional.domain.Customer;
import net.proselyte.transactional.dto.ScenarioResponse;
import net.proselyte.transactional.repository.CustomerRepository;

@Service
public class DirtyCheckingDemoService {

    private static final Logger log = LoggerFactory.getLogger(DirtyCheckingDemoService.class);

    private final CustomerRepository customerRepository;

    public DirtyCheckingDemoService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public ScenarioResponse updateLastViewed(UUID customerId) {
        Customer customer = customerRepository.findWithProfileById(customerId).orElseThrow();
        customer.getProfile().setLastViewedAt(Instant.now());
        log.atInfo()
            .addKeyValue("scenario", "dirty-checking")
            .addKeyValue("customerId", customerId)
            .addKeyValue("transactionActive", TransactionLoggingConfig.txActive())
            .log("Updated managed entity without calling save");
        return ScenarioResponse.ok("dirty-checking", TransactionLoggingConfig.txActive(),
                Map.of("saveCalled", false, "expectUpdateOnCommit", true));
    }

    @Transactional
    public ScenarioResponse flushBeforeQuery(UUID customerId) {
        Customer customer = customerRepository.findById(customerId).orElseThrow();
        customer.rename("customer-" + Instant.now().toEpochMilli());
        log.atInfo()
            .addKeyValue("scenario", "flush-before-query")
            .addKeyValue("beforeQuery", "customerRepository.count")
            .addKeyValue("expectFlush", true)
            .addKeyValue("transactionActive", TransactionLoggingConfig.txActive())
            .log("About to execute query after changing a managed entity");
        long count = customerRepository.count();
        return ScenarioResponse.ok("flush-before-query", TransactionLoggingConfig.txActive(),
                Map.of("customerCount", count, "flushIsCommit", false));
    }
}
