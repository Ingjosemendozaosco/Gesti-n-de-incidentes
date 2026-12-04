package com.example.demo.ticket.repository;

import com.example.demo.shared.domain.CommentVisibility;
import com.example.demo.ticket.entity.TicketComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketCommentRepository extends JpaRepository<TicketComment, Long> {

    List<TicketComment> findByTicketIdOrderByCreatedAtAsc(Long ticketId);

    List<TicketComment> findByTicketIdAndVisibilityOrderByCreatedAtAsc(Long ticketId, CommentVisibility visibility);

    long countByTicketIdAndVisibility(Long ticketId, CommentVisibility visibility);
}
