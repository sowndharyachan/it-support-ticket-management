
package com.cisco.training.ticket.controller;

import com.cisco.training.ticket.entity.SupportTicket;
import com.cisco.training.ticket.model.*;
import com.cisco.training.ticket.service.TicketService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.cisco.training.ticket.dto.TicketRequest;

@Controller
public class TicketPageController {

 private final TicketService service;

 public TicketPageController(TicketService service) {
  this.service = service;
 }

 @ModelAttribute
 public void enums(Model model) {
  model.addAttribute("priorities", TicketPriority.values());
  model.addAttribute("categories", TicketCategory.values());
  model.addAttribute("statuses", TicketStatus.values());
 }

 // Dashboard, search, filters and pagination
 @GetMapping("/")
 public String home(
         @RequestParam(required = false) String search,
         @RequestParam(required = false) TicketStatus status,
         @RequestParam(required = false) TicketPriority priority,
         @RequestParam(required = false) TicketCategory category,
         @RequestParam(defaultValue = "0") int page,
         Model model) {

  int currentPage = Math.max(page, 0);

  Page<SupportTicket> ticketPage = service.searchAndFilter(
          search, status, priority, category, currentPage);

  // Handle an invalid page number
  if (ticketPage.getTotalPages() > 0
          && currentPage >= ticketPage.getTotalPages()) {

   currentPage = ticketPage.getTotalPages() - 1;

   ticketPage = service.searchAndFilter(
           search, status, priority, category, currentPage);
  }

  model.addAttribute("tickets", ticketPage.getContent());
  model.addAttribute("ticketPage", ticketPage);
  model.addAttribute("currentPage", currentPage);

  model.addAttribute("ticket", new TicketRequest());

  addDashboardCounts(model);

  model.addAttribute("filterSearch",
          search == null ? "" : search);

  model.addAttribute("selectedStatus", status);
  model.addAttribute("selectedPriority", priority);
  model.addAttribute("selectedCategory", category);

  return "tickets";
 }

 // Create ticket
 @PostMapping("/tickets")
 public String create(
         @Valid @ModelAttribute("ticket") TicketRequest ticket,
         BindingResult result,
         Model model,
         RedirectAttributes redirect) {

  if (result.hasErrors()) {
   populate(model);
   return "tickets";
  }

  try {
   service.create(ticket.toEntity());

   redirect.addFlashAttribute(
           "success", "Ticket created successfully.");

   return "redirect:/";

  } catch (IllegalArgumentException ex) {

   result.reject("duplicate.ticket", ex.getMessage());
   populate(model);

   return "tickets";
  }
 }

 // Update ticket status
 @PostMapping("/tickets/{id}/status")
 public String status(
         @PathVariable Long id,
         @RequestParam TicketStatus status,
         RedirectAttributes redirect) {

  service.changeStatus(id, status);

  redirect.addFlashAttribute(
          "success", "Ticket status updated.");

  return "redirect:/";
 }

 // Assign ticket
 @PostMapping("/tickets/{id}/assign")
 public String assign(
         @PathVariable Long id,
         @RequestParam String engineer,
         RedirectAttributes redirect) {

  service.assign(id, engineer);

  redirect.addFlashAttribute(
          "success", "Ticket assigned.");

  return "redirect:/";
 }

 // Delete ticket
 @PostMapping("/tickets/{id}/delete")
 public String delete(
         @PathVariable Long id,
         RedirectAttributes redirect) {

  service.delete(id);

  redirect.addFlashAttribute(
          "success", "Ticket deleted.");

  return "redirect:/";
 }

 // Open edit page
 @GetMapping("/tickets/{id}/edit")
 public String edit(
         @PathVariable Long id,
         Model model) {


  model.addAttribute(
          "ticket",
          TicketRequest.from(service.findById(id))
  );

  return "edit-ticket";
 }

 // Save edited ticket
 @PostMapping("/tickets/{id}/edit")
 public String update(
         @PathVariable Long id,
         @Valid @ModelAttribute("ticket") TicketRequest ticket,
         BindingResult result,
         RedirectAttributes redirect) {

  if (result.hasErrors()) {
   return "edit-ticket";
  }

  try {
   service.update(id, ticket.toEntity());

   redirect.addFlashAttribute(
           "success", "Ticket updated successfully.");

   return "redirect:/";

  } catch (IllegalArgumentException ex) {

   result.reject("duplicate.ticket", ex.getMessage());

   return "edit-ticket";
  }
 }

 // Dashboard counts
 private void addDashboardCounts(Model model) {

  model.addAttribute("total", service.total());
  model.addAttribute("open", service.count(TicketStatus.OPEN));
  model.addAttribute("inProgress",
          service.count(TicketStatus.IN_PROGRESS));
  model.addAttribute("resolved",
          service.count(TicketStatus.RESOLVED));
  model.addAttribute("closed",
          service.count(TicketStatus.CLOSED));
 }

// Populate dashboard after create validation errors
private void populate(Model model) {

 Page<SupportTicket> ticketPage = service.searchAndFilter(
         null, null, null, null, 0);

 model.addAttribute("tickets", ticketPage.getContent());
 model.addAttribute("ticketPage", ticketPage);
 model.addAttribute("currentPage", 0);

 addDashboardCounts(model);

 model.addAttribute("filterSearch", "");
 model.addAttribute("selectedStatus", null);
 model.addAttribute("selectedPriority", null);
 model.addAttribute("selectedCategory", null);
}
}
