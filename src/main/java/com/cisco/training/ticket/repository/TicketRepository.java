
package com.cisco.training.ticket.repository;

import com.cisco.training.ticket.entity.SupportTicket;
import com.cisco.training.ticket.model.TicketStatus;
import com.cisco.training.ticket.model.TicketPriority;
import com.cisco.training.ticket.model.TicketCategory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TicketRepository extends JpaRepository<SupportTicket, Long> {

 List<SupportTicket> findByStatus(TicketStatus status);

 List<SupportTicket> findByTitleContainingIgnoreCaseOrRequesterNameContainingIgnoreCase(
         String title, String requesterName);

 long countByStatus(TicketStatus status);

 // Search, filter and paginate tickets
 @Query("""
            SELECT t FROM SupportTicket t
            WHERE
            (
                :search IS NULL OR :search = ''
                OR LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(t.requesterName) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(t.requesterEmail) LIKE LOWER(CONCAT('%', :search, '%'))
            )
            AND (:status IS NULL OR t.status = :status)
            AND (:priority IS NULL OR t.priority = :priority)
            AND (:category IS NULL OR t.category = :category)
            """)
 Page<SupportTicket> searchAndFilter(
         @Param("search") String search,
         @Param("status") TicketStatus status,
         @Param("priority") TicketPriority priority,
         @Param("category") TicketCategory category,
         Pageable pageable
 );

 // Duplicate check for create and update
 @Query("""
            SELECT COUNT(t) > 0
            FROM SupportTicket t
            WHERE LOWER(TRIM(t.title)) = LOWER(TRIM(:title))
            AND LOWER(TRIM(t.requesterEmail)) = LOWER(TRIM(:email))
            AND LOWER(TRIM(t.description)) = LOWER(TRIM(:description))
            AND (:excludeId IS NULL OR t.id <> :excludeId)
            """)
 boolean existsDuplicate(
         @Param("title") String title,
         @Param("email") String email,
         @Param("description") String description,
         @Param("excludeId") Long excludeId
 );
}
