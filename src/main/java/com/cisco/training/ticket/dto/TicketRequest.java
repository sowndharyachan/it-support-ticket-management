
package com.cisco.training.ticket.dto;

import com.cisco.training.ticket.entity.SupportTicket;
import com.cisco.training.ticket.model.*;
import jakarta.validation.constraints.*;

public class TicketRequest {

    @NotBlank(message = "Title is required")
    @Size(min = 5, max = 120,
            message = "Title must be between 5 and 120 characters")
    private String title;
    private Long id;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 2000,
            message = "Description must be between 10 and 2000 characters")
    private String description;

    @NotNull(message = "Category is required")
    private TicketCategory category;

    @NotNull(message = "Priority is required")
    private TicketPriority priority;

    @NotBlank(message = "Requester name is required")
    @Size(max = 80)
    private String requesterName;

    @NotBlank(message = "Requester email is required")
    @Email(message = "Enter a valid requester email")
    @Size(max = 120)
    private String requesterEmail;

    public SupportTicket toEntity() {
        SupportTicket ticket = new SupportTicket();
        ticket.setTitle(title);
        ticket.setDescription(description);
        ticket.setCategory(category);
        ticket.setPriority(priority);
        ticket.setRequesterName(requesterName);
        ticket.setRequesterEmail(requesterEmail);
        return ticket;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = description;
    }
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    public TicketCategory getCategory() { return category; }
    public void setCategory(TicketCategory category) {
        this.category = category;
    }

    public TicketPriority getPriority() { return priority; }
    public void setPriority(TicketPriority priority) {
        this.priority = priority;
    }

    public String getRequesterName() { return requesterName; }
    public void setRequesterName(String requesterName) {
        this.requesterName = requesterName;
    }

    public String getRequesterEmail() { return requesterEmail; }
    public void setRequesterEmail(String requesterEmail) {
        this.requesterEmail = requesterEmail;
    }
    public static TicketRequest from(SupportTicket ticket) {
        TicketRequest request = new TicketRequest();

        request.setId(ticket.getId());
        request.setTitle(ticket.getTitle());
        request.setDescription(ticket.getDescription());
        request.setCategory(ticket.getCategory());
        request.setPriority(ticket.getPriority());
        request.setRequesterName(ticket.getRequesterName());
        request.setRequesterEmail(ticket.getRequesterEmail());

        return request;
    }
}
