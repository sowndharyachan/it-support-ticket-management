
package com.cisco.training.ticket.service;

import com.cisco.training.ticket.entity.*;
import com.cisco.training.ticket.exception.TicketNotFoundException;
import com.cisco.training.ticket.model.*;
import com.cisco.training.ticket.repository.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TicketService {

 private final TicketRepository tickets;
 private final TicketCommentRepository comments;

 private static final int PAGE_SIZE = 5;

 public TicketService(
         TicketRepository tickets,
         TicketCommentRepository comments) {
  this.tickets = tickets;
  this.comments = comments;
 }

 @Transactional(readOnly = true)
 public List<SupportTicket> findAll() {
  return tickets.findAll(
          Sort.by(Sort.Direction.DESC, "createdAt"));
 }

 // Search, filter and paginate tickets
 @Transactional(readOnly = true)
 public Page<SupportTicket> searchAndFilter(
         String search,
         TicketStatus status,
         TicketPriority priority,
         TicketCategory category,
         int page) {

  String keyword = search == null ? null : search.trim();

  Pageable pageable = PageRequest.of(
          Math.max(page, 0),
          PAGE_SIZE,
          Sort.by(Sort.Direction.DESC, "createdAt")
  );

  return tickets.searchAndFilter(
          keyword,
          status,
          priority,
          category,
          pageable
  );
 }

 @Transactional(readOnly = true)
 public SupportTicket findById(Long id) {
  return tickets.findById(id)
          .orElseThrow(() -> new TicketNotFoundException(id));
 }

 // Create ticket with duplicate validation
 public SupportTicket create(SupportTicket ticket) {

  String title = ticket.getTitle().trim();
  String email = ticket.getRequesterEmail().trim();
  String description = ticket.getDescription().trim();

  boolean duplicate = tickets.existsDuplicate(
          title, email, description, null);

  if (duplicate) {
   throw new IllegalArgumentException(
           "A similar ticket already exists. Please check your existing tickets.");
  }

  ticket.setTitle(title);
  ticket.setRequesterEmail(email);
  ticket.setDescription(description);
  ticket.setStatus(TicketStatus.OPEN);

  return tickets.save(ticket);
 }

 // Update ticket with duplicate validation
 public SupportTicket update(Long id, SupportTicket input) {

  SupportTicket ticket = findById(id);

  String title = input.getTitle().trim();
  String email = input.getRequesterEmail().trim();
  String description = input.getDescription().trim();

  boolean duplicate = tickets.existsDuplicate(
          title, email, description, id);

  if (duplicate) {
   throw new IllegalArgumentException(
           "Another ticket with the same title, email and description already exists.");
  }

  ticket.setTitle(title);
  ticket.setDescription(description);
  ticket.setCategory(input.getCategory());
  ticket.setPriority(input.getPriority());
  ticket.setRequesterName(input.getRequesterName());
  ticket.setRequesterEmail(email);

  return tickets.save(ticket);
 }

 public SupportTicket assign(Long id, String engineer) {

  if (engineer == null || engineer.isBlank()
          || engineer.trim().length() > 80) {
   throw new IllegalArgumentException(
           "Engineer name is required (maximum 80 characters)");
  }

  SupportTicket ticket = findById(id);
  ticket.setAssignedEngineer(engineer.trim());

  return tickets.save(ticket);
 }

 public SupportTicket changeStatus(Long id, TicketStatus status) {

  if (status == null) {
   throw new IllegalArgumentException("A valid status is required");
  }

  SupportTicket ticket = findById(id);
  ticket.setStatus(status);

  return tickets.save(ticket);
 }

 public void delete(Long id) {
  tickets.delete(findById(id));
 }

 public TicketComment addComment(Long id, TicketComment comment) {
  comment.setTicket(findById(id));
  return comments.save(comment);
 }

 @Transactional(readOnly = true)
 public List<TicketComment> comments(Long id) {
  findById(id);
  return comments.findByTicketIdOrderByCreatedAtDesc(id);
 }

 @Transactional(readOnly = true)
 public long count(TicketStatus status) {
  return tickets.countByStatus(status);
 }

 @Transactional(readOnly = true)
 public long total() {
  return tickets.count();
 }
}
