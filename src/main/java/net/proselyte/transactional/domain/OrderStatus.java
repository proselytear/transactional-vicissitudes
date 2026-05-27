package net.proselyte.transactional.domain;

public enum OrderStatus {
    NEW,
    PAYMENT_PENDING,
    PAID,
    FAILED,
    CANCELLED
}
