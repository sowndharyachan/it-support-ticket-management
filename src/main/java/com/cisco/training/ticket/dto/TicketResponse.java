
package com.cisco.training.ticket.dto;

import com.cisco.training.ticket.entity.SupportTicket;
import com.cisco.training.ticket.model.*;

import java.time.LocalDateTime;

public class TicketResponse {

    private Long id;
    private String title;
    private String description;
    private TicketCategory category;
    private TicketPriority priority;
    private TicketStatus status;
    private String requesterName;
    private String requesterEmail;
    private String assignedEngineer;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static TicketResponse from(SupportTicket ticket) {
        TicketResponse response = new TicketResponse();
        response.id = ticket.getId();
        response.title = ticket.getTitle();
        response.description = ticket.getDescription();
        response.category = ticket.getCategory();
        response.priority = ticket.getPriority();
        response.status = ticket.getStatus();
        response.requesterName = ticket.getRequesterName();
        response.requesterEmail = ticket.getRequesterEmail();
        response.assignedEngineer = ticket.getAssignedEngineer();
        response.createdAt = ticket.getCreatedAt();
        response.updatedAt = ticket.getUpdatedAt();
        return response;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TicketCategory getCategory() { return category; }
    public TicketPriority getPriority() { return priority; }
    public TicketStatus getStatus() { return status; }
    public String getRequesterName() { return requesterName; }
    public String getRequesterEmail() { return requesterEmail; }
    public String getAssignedEngineer() { return assignedEngineer; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
