package net.proselyte.transactional.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import net.proselyte.transactional.domain.PaymentAttempt;

public interface PaymentAttemptRepository extends JpaRepository<PaymentAttempt, UUID> {
}
