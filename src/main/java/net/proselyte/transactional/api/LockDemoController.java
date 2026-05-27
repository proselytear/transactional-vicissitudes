package net.proselyte.transactional.api;

import java.util.Map;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import net.proselyte.transactional.application.LockDemoService;
import net.proselyte.transactional.dto.ScenarioResponse;

@RestController
@RequestMapping("/api/locks")
public class LockDemoController {

    private final LockDemoService lockDemoService;

    public LockDemoController(LockDemoService lockDemoService) {
        this.lockDemoService = lockDemoService;
    }

    @PostMapping("/hold/{orderId}")
    ScenarioResponse hold(@PathVariable UUID orderId, @RequestParam(defaultValue = "10000") long holdMs) {
        return lockDemoService.holdLock(orderId, holdMs);
    }

    @PostMapping("/update/{orderId}")
    ScenarioResponse update(@PathVariable UUID orderId) {
        return lockDemoService.update(orderId);
    }

    @GetMapping("/postgres")
    Map<String, Object> postgres() {
        return lockDemoService.postgresDiagnostics();
    }
}
