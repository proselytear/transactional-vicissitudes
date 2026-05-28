package net.proselyte.transactional.api;

import java.util.UUID;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.proselyte.transactional.application.SelfInvocationBrokenService;
import net.proselyte.transactional.application.SelfInvocationFixedFacade;
import net.proselyte.transactional.dto.ScenarioResponse;
import net.proselyte.transactional.repository.CustomerRepository;

@RestController
@RequestMapping("/api/self-invocation")
public class SelfInvocationController {

    private final SelfInvocationBrokenService brokenService;
    private final SelfInvocationFixedFacade fixedFacade;
    private final CustomerRepository customerRepository;

    public SelfInvocationController(SelfInvocationBrokenService brokenService, SelfInvocationFixedFacade fixedFacade,
            CustomerRepository customerRepository) {
        this.brokenService = brokenService;
        this.fixedFacade = fixedFacade;
        this.customerRepository = customerRepository;
    }

    @PostMapping("/broken")
    ScenarioResponse broken() {
        return brokenService.outer(firstCustomerId());
    }

    @PostMapping("/fixed")
    ScenarioResponse fixed() {
        return fixedFacade.outer(firstCustomerId());
    }

    private UUID firstCustomerId() {
        return customerRepository.findFirstByOrderByCreatedAtAsc().orElseThrow().getId();
    }
}
