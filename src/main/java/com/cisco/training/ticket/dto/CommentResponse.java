
package com.cisco.training.ticket.dto;

import com.cisco.training.ticket.entity.TicketComment;
import java.time.LocalDateTime;

public class CommentResponse {

    private Long id;
    private String comment;
    private String author;
    private Long ticketId;
    private LocalDateTime createdAt;

    public static CommentResponse from(TicketComment entity) {
        CommentResponse response = new CommentResponse();
        response.id = entity.getId();
        response.comment = entity.getComment();
        response.author = entity.getAuthor();
        response.ticketId = entity.getTicket() == null
                ? null
                : entity.getTicket().getId();
        response.createdAt = entity.getCreatedAt();
        return response;
    }

    public Long getId() { return id; }
    public String getComment() { return comment; }
    public String getAuthor() { return author; }
    public Long getTicketId() { return ticketId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
