package net.proselyte.transactional.domain;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "customer_profiles")
public class CustomerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false, unique = true)
    private Customer customer;

    @Column(nullable = false)
    private String phone;

    @Column(nullable = false)
    private String loyaltyLevel;

    private Instant lastViewedAt;

    protected CustomerProfile() {
    }

    public CustomerProfile(String phone, String loyaltyLevel) {
        this.phone = phone;
        this.loyaltyLevel = loyaltyLevel;
    }

    void attachCustomer(Customer customer) {
        this.customer = customer;
    }

    public void setLastViewedAt(Instant lastViewedAt) {
        this.lastViewedAt = lastViewedAt;
    }

    public UUID getId() {
        return id;
    }

    public String getPhone() {
        return phone;
    }

    public String getLoyaltyLevel() {
        return loyaltyLevel;
    }

    public Instant getLastViewedAt() {
        return lastViewedAt;
    }
}
