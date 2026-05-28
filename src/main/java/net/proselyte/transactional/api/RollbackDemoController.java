package net.proselyte.transactional.api;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.proselyte.transactional.application.RollbackRulesDemoService;
import net.proselyte.transactional.dto.ScenarioResponse;
import net.proselyte.transactional.repository.CustomerRepository;
import net.proselyte.transactional.repository.OrderRepository;

@RestController
@RequestMapping("/api/rollback")
public class RollbackDemoController {

    private final RollbackRulesDemoService rollbackRulesDemoService;
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    public RollbackDemoController(RollbackRulesDemoService rollbackRulesDemoService,
            CustomerRepository customerRepository, OrderRepository orderRepository) {
        this.rollbackRulesDemoService = rollbackRulesDemoService;
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    @PostMapping("/runtime-exception")
    ScenarioResponse runtimeException() {
        return run("runtime-exception", () -> rollbackRulesDemoService.runtimeExceptionRollback(firstCustomerId()));
    }

    @PostMapping("/checked-exception")
    ScenarioResponse checkedException() {
        return run("checked-exception", () -> rollbackRulesDemoService.checkedExceptionNoRollbackByDefault(firstCustomerId()));
    }

    @PostMapping("/checked-exception-rollback-for")
    ScenarioResponse checkedExceptionRollbackFor() {
        return run("checked-exception-rollback-for",
                () -> rollbackRulesDemoService.checkedExceptionRollbackFor(firstCustomerId()));
    }

    @GetMapping("/state")
    Map<String, Object> state() {
        return Map.of("orders", orderRepository.count());
    }

    private ScenarioResponse run(String scenario, CheckedRunnable runnable) {
        long before = orderRepository.count();
        String exceptionType = "none";
        try {
            runnable.run();
        }
        catch (Exception ex) {
            exceptionType = ex.getClass().getSimpleName();
        }
        long after = orderRepository.count();
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("before", before);
        details.put("after", after);
        details.put("delta", after - before);
        details.put("exception", exceptionType);
        return ScenarioResponse.ok("rollback-" + scenario, false, details);
    }

    private UUID firstCustomerId() {
        return customerRepository.findFirstByOrderByCreatedAtAsc().orElseThrow().getId();
    }

    @FunctionalInterface
    private interface CheckedRunnable {
        void run() throws IOException;
    }
}
