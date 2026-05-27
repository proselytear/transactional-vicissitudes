package net.proselyte.transactional.domain;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "payment_attempts")
public class PaymentAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID orderId;

    private String externalPaymentId;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false, columnDefinition = "text")
    private String requestPayload;

    @Column(columnDefinition = "text")
    private String responsePayload;

    @Column(nullable = false)
    private Instant createdAt;

    protected PaymentAttempt() {
    }

    public PaymentAttempt(UUID orderId, String externalPaymentId, String status, String requestPayload,
            String responsePayload) {
        this.orderId = orderId;
        this.externalPaymentId = externalPaymentId;
        this.status = status;
        this.requestPayload = requestPayload;
        this.responsePayload = responsePayload;
    }

    @PrePersist
    void prePersist() {
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public String getExternalPaymentId() {
        return externalPaymentId;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
