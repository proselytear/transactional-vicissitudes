package net.proselyte.transactional.api;

import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.proselyte.transactional.application.OrderFacade;
import net.proselyte.transactional.dto.CreateOrderRequest;
import net.proselyte.transactional.dto.CreateOrderResponse;
import net.proselyte.transactional.repository.OrderRepository;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderFacade orderFacade;
    private final OrderRepository orderRepository;

    public OrderController(OrderFacade orderFacade, OrderRepository orderRepository) {
        this.orderFacade = orderFacade;
        this.orderRepository = orderRepository;
    }

    @PostMapping("/bad-http-inside-transaction")
    CreateOrderResponse bad(@Valid @RequestBody CreateOrderRequest request) {
        return orderFacade.createBad(request);
    }

    @PostMapping("/good-short-transaction")
    CreateOrderResponse good(@Valid @RequestBody CreateOrderRequest request) {
        return orderFacade.createGood(request);
    }

    @PostMapping("/requires-new-audit")
    CreateOrderResponse requiresNew(@Valid @RequestBody CreateOrderRequest request) {
        return orderFacade.createRequiresNewAudit(request);
    }

    @PostMapping("/outbox")
    CreateOrderResponse outbox(@Valid @RequestBody CreateOrderRequest request) {
        return orderFacade.createOutbox(request);
    }

    @PostMapping("/after-commit")
    CreateOrderResponse afterCommit(@Valid @RequestBody CreateOrderRequest request) {
        return orderFacade.createAfterCommit(request);
    }

    @GetMapping("/{id}")
    CreateOrderResponse find(@PathVariable UUID id) {
        return orderRepository.findById(id).map(CreateOrderResponse::from).orElseThrow();
    }
}
