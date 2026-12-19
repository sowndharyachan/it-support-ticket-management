
package com.cisco.training.ticket.dto;

import com.cisco.training.ticket.entity.TicketComment;
import jakarta.validation.constraints.*;

public class CommentRequest {

    @NotBlank(message = "Comment is required")
    @Size(min = 2, max = 1000,
            message = "Comment must be between 2 and 1000 characters")
    private String comment;

    @NotBlank(message = "Author name is required")
    @Size(max = 80)
    private String author;

    public TicketComment toEntity() {
        TicketComment entity = new TicketComment();
        entity.setComment(comment);
        entity.setAuthor(author);
        return entity;
    }

    public String getComment() { return comment; }
    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getAuthor() { return author; }
    public void setAuthor(String author) {
        this.author = author;
    }
}
