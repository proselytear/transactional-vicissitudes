package net.proselyte.transactional.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(
        UUID customerId,
        @NotNull @DecimalMin("0.01") BigDecimal amount) {
}
