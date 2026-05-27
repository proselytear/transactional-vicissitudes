package net.proselyte.transactional.domain;

public enum OutboxStatus {
    PENDING,
    PUBLISHED,
    FAILED
}
