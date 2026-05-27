package net.proselyte.transactional.api;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.proselyte.transactional.application.DirtyCheckingDemoService;
import net.proselyte.transactional.application.LazyLoadingDemoService;
import net.proselyte.transactional.dto.ScenarioResponse;

@RestController
@RequestMapping("/api/hibernate")
public class HibernateDemoController {

    private final DirtyCheckingDemoService dirtyCheckingDemoService;
    private final LazyLoadingDemoService lazyLoadingDemoService;

    public HibernateDemoController(DirtyCheckingDemoService dirtyCheckingDemoService,
            LazyLoadingDemoService lazyLoadingDemoService) {
        this.dirtyCheckingDemoService = dirtyCheckingDemoService;
        this.lazyLoadingDemoService = lazyLoadingDemoService;
    }

    @PostMapping("/dirty-checking/{customerId}")
    ScenarioResponse dirtyChecking(@PathVariable UUID customerId) {
        return dirtyCheckingDemoService.updateLastViewed(customerId);
    }

    @PostMapping("/flush-before-query/{customerId}")
    ScenarioResponse flushBeforeQuery(@PathVariable UUID customerId) {
        return dirtyCheckingDemoService.flushBeforeQuery(customerId);
    }

    @GetMapping("/lazy-loading/{customerId}")
    ScenarioResponse lazyLoading(@PathVariable UUID customerId) {
        return lazyLoadingDemoService.lazyLoading(customerId);
    }

    @GetMapping("/n-plus-one")
    List<Map<String, Object>> nPlusOne() {
        return lazyLoadingDemoService.listCustomersBad();
    }

    @GetMapping("/n-plus-one-fixed")
    List<Map<String, Object>> nPlusOneFixed() {
        return lazyLoadingDemoService.listCustomersFixed();
    }
}
