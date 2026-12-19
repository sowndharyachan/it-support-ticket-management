package com.cisco.training.ticket.entity;
import com.cisco.training.ticket.model.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
@Entity
@Table(name="support_tickets")
public class SupportTicket {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @NotBlank(message="Title is required") @Size(min=5,max=120,message="Title must be between 5 and 120 characters")
 @Column(nullable=false,length=120) private String title;
 @NotBlank(message="Description is required") @Size(min=10,max=2000,message="Description must be between 10 and 2000 characters")
 @Column(nullable=false,length=2000) private String description;
 @NotNull(message="Category is required") @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private TicketCategory category;
 @NotNull(message="Priority is required") @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private TicketPriority priority;
 @NotNull @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private TicketStatus status=TicketStatus.OPEN;
 @NotBlank(message="Requester name is required") @Size(max=80) @Column(name="requester_name",nullable=false,length=80) private String requesterName;
 @NotBlank(message="Requester email is required") @Email(message="Enter a valid requester email") @Size(max=120) @Column(name="requester_email",nullable=false,length=120) private String requesterEmail;
 @Size(max=80) @Column(name="assigned_engineer",length=80) private String assignedEngineer;
 @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
 @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
 @PrePersist void onCreate(){createdAt=LocalDateTime.now();updatedAt=createdAt;if(status==null)status=TicketStatus.OPEN;}
 @PreUpdate void onUpdate(){updatedAt=LocalDateTime.now();}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public TicketCategory getCategory(){return category;} public void setCategory(TicketCategory v){category=v;}
 public TicketPriority getPriority(){return priority;} public void setPriority(TicketPriority v){priority=v;}
 public TicketStatus getStatus(){return status;} public void setStatus(TicketStatus v){status=v;}
 public String getRequesterName(){return requesterName;} public void setRequesterName(String v){requesterName=v;}
 public String getRequesterEmail(){return requesterEmail;} public void setRequesterEmail(String v){requesterEmail=v;}
 public String getAssignedEngineer(){return assignedEngineer;} public void setAssignedEngineer(String v){assignedEngineer=v;}
 public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}
