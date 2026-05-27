package net.proselyte.transactional;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import net.proselyte.transactional.domain.Customer;
import net.proselyte.transactional.domain.CustomerProfile;
import net.proselyte.transactional.repository.CustomerRepository;

@SpringBootTest(properties = {
        "spring.task.scheduling.enabled=false",
        "demo.outbox.enabled=false",
        "management.tracing.export.otlp.enabled=false",
        "management.otlp.metrics.export.enabled=false",
        "management.logging.export.otlp.enabled=false",
        "demo.payment.base-url=http://localhost:1"
})
abstract class AbstractIntegrationTest {

    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
        .withDatabaseName("txdemo")
        .withUsername("txdemo")
        .withPassword("txdemo");

    static {
        POSTGRES.start();
    }

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    CustomerRepository customerRepository;

    UUID customerId;

    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @BeforeEach
    void resetDatabase() {
        jdbcTemplate.execute("truncate table payment_attempts, audit_events, outbox_messages, orders, customer_profiles, customers cascade");
        Customer customer = new Customer("Test Customer");
        customer.attachProfile(new CustomerProfile("+1-555-0000", "TEST"));
        this.customerId = customerRepository.save(customer).getId();
    }
}
