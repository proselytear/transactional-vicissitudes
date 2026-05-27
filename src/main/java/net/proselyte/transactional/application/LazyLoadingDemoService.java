package net.proselyte.transactional.application;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.proselyte.transactional.config.TransactionLoggingConfig;
import net.proselyte.transactional.domain.Customer;
import net.proselyte.transactional.dto.ScenarioResponse;
import net.proselyte.transactional.repository.CustomerRepository;

@Service
public class LazyLoadingDemoService {

    private final CustomerRepository customerRepository;

    public LazyLoadingDemoService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public ScenarioResponse lazyLoading(UUID customerId) {
        Customer customer = customerRepository.findById(customerId).orElseThrow();
        int orderCount = customer.getOrders().size();
        return ScenarioResponse.ok("lazy-loading", TransactionLoggingConfig.txActive(),
                Map.of("customerId", customerId, "orderCount", orderCount));
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listCustomersBad() {
        return customerRepository.findAll().stream()
            .map(customer -> Map.<String, Object>of(
                    "id", customer.getId(),
                    "name", customer.getName(),
                    "orders", customer.getOrders().size()))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listCustomersFixed() {
        return customerRepository.findAllWithOrdersAndProfile().stream()
            .map(customer -> Map.<String, Object>of(
                    "id", customer.getId(),
                    "name", customer.getName(),
                    "orders", customer.getOrders().size(),
                    "loyaltyLevel", customer.getProfile().getLoyaltyLevel()))
            .toList();
    }
}
