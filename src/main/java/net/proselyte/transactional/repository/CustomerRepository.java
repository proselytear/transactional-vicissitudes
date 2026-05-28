package net.proselyte.transactional.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import net.proselyte.transactional.domain.Customer;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    Optional<Customer> findFirstByOrderByCreatedAtAsc();

    @EntityGraph(attributePaths = "profile")
    Optional<Customer> findWithProfileById(UUID id);

    @Query("select distinct c from Customer c left join fetch c.profile left join fetch c.orders")
    List<Customer> findAllWithOrdersAndProfile();
}
