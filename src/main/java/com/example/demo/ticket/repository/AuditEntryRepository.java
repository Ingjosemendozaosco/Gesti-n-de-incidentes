package com.example.demo.ticket.repository;

import com.example.demo.ticket.entity.AuditEntry;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditEntryRepository extends JpaRepository<AuditEntry, Long> {

    @EntityGraph(attributePaths = {"actor", "ticket"})
    List<AuditEntry> findByTicketIdOrderByCreatedAtDesc(Long ticketId);

    @EntityGraph(attributePaths = {"actor", "ticket"})
    List<AuditEntry> findTop12ByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"actor", "ticket"})
    List<AuditEntry> findTop60ByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"actor", "ticket"})
    List<AuditEntry> findTop40ByActorIdOrderByCreatedAtDesc(Long actorId);
}
