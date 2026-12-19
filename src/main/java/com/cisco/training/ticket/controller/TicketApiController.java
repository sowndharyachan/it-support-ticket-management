
package com.cisco.training.ticket.controller;

import com.cisco.training.ticket.dto.*;
import com.cisco.training.ticket.model.TicketStatus;
import com.cisco.training.ticket.service.TicketService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
public class TicketApiController {

 private final TicketService service;

 public TicketApiController(TicketService service) {
  this.service = service;
 }

 @GetMapping
 public List<TicketResponse> all() {
  return service.findAll()
          .stream()
          .map(TicketResponse::from)
          .toList();
 }

 @GetMapping("/{id}")
 public TicketResponse one(@PathVariable Long id) {
  return TicketResponse.from(service.findById(id));
 }

 @PostMapping
 public ResponseEntity<TicketResponse> create(
         @Valid @RequestBody TicketRequest request) {

  TicketResponse response =
          TicketResponse.from(service.create(request.toEntity()));

  return ResponseEntity.status(HttpStatus.CREATED).body(response);
 }

 @PutMapping("/{id}")
 public TicketResponse update(
         @PathVariable Long id,
         @Valid @RequestBody TicketRequest request) {

  return TicketResponse.from(
          service.update(id, request.toEntity()));
 }

 @PatchMapping("/{id}/assign")
 public TicketResponse assign(
         @PathVariable Long id,
         @RequestParam String engineer) {

  return TicketResponse.from(service.assign(id, engineer));
 }

 @PatchMapping("/{id}/status")
 public TicketResponse status(
         @PathVariable Long id,
         @RequestParam TicketStatus value) {

  return TicketResponse.from(service.changeStatus(id, value));
 }

 @DeleteMapping("/{id}")
 public ResponseEntity<Void> delete(@PathVariable Long id) {
  service.delete(id);
  return ResponseEntity.noContent().build();
 }

 @GetMapping("/{id}/comments")
 public List<CommentResponse> comments(@PathVariable Long id) {
  return service.comments(id)
          .stream()
          .map(CommentResponse::from)
          .toList();
 }

 @PostMapping("/{id}/comments")
 public ResponseEntity<CommentResponse> comment(
         @PathVariable Long id,
         @Valid @RequestBody CommentRequest request) {

  CommentResponse response =
          CommentResponse.from(
                  service.addComment(id, request.toEntity()));

  return ResponseEntity.status(HttpStatus.CREATED).body(response);
 }

 @GetMapping("/dashboard")
 public Map<String, Long> dashboard() {
  return Map.of(
          "total", service.total(),
          "open", service.count(TicketStatus.OPEN),
          "inProgress", service.count(TicketStatus.IN_PROGRESS),
          "resolved", service.count(TicketStatus.RESOLVED),
          "closed", service.count(TicketStatus.CLOSED)
  );
 }
}
