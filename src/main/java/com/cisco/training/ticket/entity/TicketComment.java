package com.cisco.training.ticket.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
@Entity
@Table(name="ticket_comments")
public class TicketComment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @NotBlank(message="Comment is required") @Size(min=2,max=1000,message="Comment must be between 2 and 1000 characters")
 @Column(nullable=false,length=1000) private String comment;
 @NotBlank(message="Author name is required") @Size(max=80)
 @Column(nullable=false,length=80) private String author;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="ticket_id",nullable=false) private SupportTicket ticket;
 @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
 @PrePersist void onCreate(){createdAt=LocalDateTime.now();}
 public Long getId(){return id;} public String getComment(){return comment;} public void setComment(String v){comment=v;}
 public String getAuthor(){return author;} public void setAuthor(String v){author=v;}
 public SupportTicket getTicket(){return ticket;} public void setTicket(SupportTicket v){ticket=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
