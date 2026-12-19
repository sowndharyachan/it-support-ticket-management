package com.cisco.training.ticket.repository;
import com.cisco.training.ticket.entity.TicketComment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TicketCommentRepository extends JpaRepository<TicketComment,Long> {
 List<TicketComment> findByTicketIdOrderByCreatedAtDesc(Long ticketId);
}
