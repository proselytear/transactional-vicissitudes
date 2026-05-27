package net.proselyte.transactional.external;

public record PaymentResponse(
        String externalPaymentId,
        String status) {
}
