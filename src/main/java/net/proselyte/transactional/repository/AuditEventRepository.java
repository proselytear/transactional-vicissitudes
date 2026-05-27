package net.proselyte.transactional.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import net.proselyte.transactional.domain.AuditEvent;

public interface AuditEventRepository extends JpaRepository<AuditEvent, UUID> {
}
