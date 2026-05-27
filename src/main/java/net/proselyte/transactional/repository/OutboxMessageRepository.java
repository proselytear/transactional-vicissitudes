package net.proselyte.transactional.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import net.proselyte.transactional.domain.OutboxMessage;
import net.proselyte.transactional.domain.OutboxStatus;

public interface OutboxMessageRepository extends JpaRepository<OutboxMessage, UUID> {

    long countByStatus(OutboxStatus status);

    List<OutboxMessage> findTop20ByStatusOrderByCreatedAtAsc(OutboxStatus status);
}
