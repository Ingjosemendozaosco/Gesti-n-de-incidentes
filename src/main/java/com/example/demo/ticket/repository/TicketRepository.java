package com.example.demo.ticket.repository;

import com.example.demo.shared.domain.Priority;
import com.example.demo.shared.domain.TicketStatus;
import com.example.demo.ticket.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByCodeIgnoreCase(String code);

    Optional<Ticket> findTopByOrderByIdDesc();

    List<Ticket> findAllByOrderByUpdatedAtDesc();

    List<Ticket> findByAssigneeIdOrderByUpdatedAtDesc(Long assigneeId);

    List<Ticket> findByReporterIdOrderByUpdatedAtDesc(Long reporterId);

    List<Ticket> findByStatusOrderByUpdatedAtDesc(TicketStatus status);

    List<Ticket> findByStatusNotOrderByDueAtAsc(TicketStatus status);

    long countByStatus(TicketStatus status);

    long countByStatusNot(TicketStatus status);

    long countByBlockedTrueAndStatusNot(TicketStatus status);

    long countByAssigneeIsNullAndStatusNot(TicketStatus status);

    long countByAssigneeIdAndStatusNot(Long assigneeId, TicketStatus status);

    long countByAssigneeIdAndStatus(Long assigneeId, TicketStatus status);

    long countByReviewerIdAndStatus(Long reviewerId, TicketStatus status);

    long countByReporterId(Long reporterId);

    /** Tickets con el cronómetro en marcha por parte de un usuario. */
    long countByTimeTrackingByIdAndTimeTrackingStartAtIsNotNull(Long userId);

    /** Último cronómetro activo del usuario, para el mini-reproductor. */
    Optional<Ticket> findTopByTimeTrackingByIdAndTimeTrackingStartAtIsNotNullOrderByTimeTrackingStartAtDesc(
            Long userId);

    /** Hijos agrupados bajo un ticket padre (duplicados). */
    List<Ticket> findByParentTicketIdOrderByIdAsc(Long parentId);

    /** Enlace público de solo lectura para el cliente. */
    Optional<Ticket> findByPublicTokenIgnoreCase(String token);

    /** Último ticket pausado por un usuario, para retomar desde el panel. */
    Optional<Ticket> findTopByAssigneeIdAndTimeTrackingEndAtIsNotNullOrderByTimeTrackingEndAtDesc(Long assigneeId);

    /** Méritos: tickets resueltos por un desarrollador. */
    List<Ticket> findByAssigneeIdAndStatusAndResolvedAtIsNotNullOrderByResolvedAtDesc(
            Long assigneeId, TicketStatus status);

    long countByPriorityAndStatusNot(Priority priority, TicketStatus status);

    long countByResolvedAtBetween(LocalDateTime from, LocalDateTime to);

    long countByCreatedAtBetween(LocalDateTime from, LocalDateTime to);

    long countByProjectIdAndStatusNot(Long projectId, TicketStatus status);

    long countByProjectIdAndPriorityAndStatusNot(Long projectId, Priority priority, TicketStatus status);

    long countByProjectIdAndStatus(Long projectId, TicketStatus status);

    long countByProjectId(Long projectId);

    @Query("""
            select t from Ticket t
            where lower(t.code) like lower(concat('%', :q, '%'))
               or lower(t.title) like lower(concat('%', :q, '%'))
               or lower(t.description) like lower(concat('%', :q, '%'))
               or lower(coalesce(t.client, '')) like lower(concat('%', :q, '%'))
            order by t.updatedAt desc
            """)
    List<Ticket> search(@Param("q") String query);

    @Query("""
            select t from Ticket t
            where t.status <> com.example.demo.shared.domain.TicketStatus.RESOLVED
              and (t.priority = com.example.demo.shared.domain.Priority.CRITICAL or t.blocked = true)
            order by t.dueAt asc
            """)
    List<Ticket> findCriticalOrBlocked();
}
