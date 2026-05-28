package net.proselyte.transactional.api;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.IntStream;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.proselyte.transactional.domain.Customer;
import net.proselyte.transactional.domain.CustomerProfile;
import net.proselyte.transactional.domain.Order;
import net.proselyte.transactional.metrics.HikariMetricsReader;
import net.proselyte.transactional.repository.AuditEventRepository;
import net.proselyte.transactional.repository.CustomerRepository;
import net.proselyte.transactional.repository.OrderRepository;
import net.proselyte.transactional.repository.OutboxMessageRepository;
import net.proselyte.transactional.repository.PaymentAttemptRepository;

@RestController
@RequestMapping("/api/demo")
public class DemoController {

    private final JdbcTemplate jdbcTemplate;
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final PaymentAttemptRepository paymentAttemptRepository;
    private final AuditEventRepository auditEventRepository;
    private final OutboxMessageRepository outboxMessageRepository;
    private final HikariMetricsReader hikariMetricsReader;

    public DemoController(JdbcTemplate jdbcTemplate, CustomerRepository customerRepository,
            OrderRepository orderRepository, PaymentAttemptRepository paymentAttemptRepository,
            AuditEventRepository auditEventRepository, OutboxMessageRepository outboxMessageRepository,
            HikariMetricsReader hikariMetricsReader) {
        this.jdbcTemplate = jdbcTemplate;
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
        this.paymentAttemptRepository = paymentAttemptRepository;
        this.auditEventRepository = auditEventRepository;
        this.outboxMessageRepository = outboxMessageRepository;
        this.hikariMetricsReader = hikariMetricsReader;
    }

    @PostMapping("/reset")
    @Transactional
    Map<String, Object> reset() {
        jdbcTemplate.execute("truncate table payment_attempts, audit_events, outbox_messages, orders, customer_profiles, customers cascade");
        return state();
    }

    @PostMapping("/seed")
    @Transactional
    Map<String, Object> seed() {
        if (customerRepository.count() > 0) {
            return state();
        }
        IntStream.rangeClosed(1, 25).forEach(index -> {
            Customer customer = new Customer("Demo Customer " + index);
            customer.attachProfile(new CustomerProfile("+1-555-010" + index, index % 3 == 0 ? "GOLD" : "BASIC"));
            Customer saved = customerRepository.save(customer);
            IntStream.rangeClosed(1, 3).forEach(orderIndex -> orderRepository.save(
                    Order.newOrder(saved.getId(), new BigDecimal("%d.%02d".formatted(30 + index, orderIndex)))));
        });
        return state();
    }

    @GetMapping("/state")
    Map<String, Object> state() {
        Map<String, Object> state = new LinkedHashMap<>();
        state.put("customers", customerRepository.count());
        state.put("orders", orderRepository.count());
        state.put("paymentAttempts", paymentAttemptRepository.count());
        state.put("auditEvents", auditEventRepository.count());
        state.put("outboxMessages", outboxMessageRepository.count());
        state.put("latestOrders", orderRepository.findTop20ByOrderByCreatedAtDesc().stream()
            .map(order -> Map.of("id", order.getId(), "orderNumber", order.getOrderNumber(), "status",
                    order.getStatus(), "amount", order.getAmount()))
            .toList());
        return state;
    }

    @GetMapping("/hikari")
    Map<String, Object> hikari() {
        return hikariMetricsReader.snapshot();
    }

    @GetMapping("/first-customer-id")
    Map<String, UUID> firstCustomerId() {
        return Map.of("customerId", customerRepository.findFirstByOrderByCreatedAtAsc().orElseThrow().getId());
    }
}
