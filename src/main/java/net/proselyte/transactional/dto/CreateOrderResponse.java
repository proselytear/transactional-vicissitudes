package net.proselyte.transactional.dto;

import java.math.BigDecimal;
import java.util.UUID;

import net.proselyte.transactional.domain.Order;
import net.proselyte.transactional.domain.OrderStatus;

public record CreateOrderResponse(
        UUID id,
        String orderNumber,
        UUID customerId,
        OrderStatus status,
        BigDecimal amount,
        String paymentExternalId) {

    public static CreateOrderResponse from(Order order) {
        return new CreateOrderResponse(order.getId(), order.getOrderNumber(), order.getCustomerId(),
                order.getStatus(), order.getAmount(), order.getPaymentExternalId());
    }
}
