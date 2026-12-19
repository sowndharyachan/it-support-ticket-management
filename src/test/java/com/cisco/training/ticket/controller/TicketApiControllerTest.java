
package com.cisco.training.ticket.controller;

import com.cisco.training.ticket.entity.SupportTicket;
import com.cisco.training.ticket.entity.TicketComment;
import com.cisco.training.ticket.exception.TicketNotFoundException;
import com.cisco.training.ticket.model.*;
import com.cisco.training.ticket.service.TicketService;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TicketApiController.class)
class TicketApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TicketService service;

    private SupportTicket sampleTicket() {
        SupportTicket ticket = new SupportTicket();
        ticket.setId(1L);
        ticket.setTitle("Application issue");
        ticket.setDescription("Unable to access the application");
        ticket.setCategory(TicketCategory.SOFTWARE);
        ticket.setPriority(TicketPriority.HIGH);
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setRequesterName("John");
        ticket.setRequesterEmail("john@example.com");
        return ticket;
    }

    private TicketComment sampleComment() {
        TicketComment comment = new TicketComment();
        comment.setComment("Issue is being investigated");
        comment.setAuthor("Support Engineer");
        return comment;
    }

    @Test
    void getAllTicketsShouldReturn200() throws Exception {
        when(service.findAll()).thenReturn(List.of(sampleTicket()));

        mockMvc.perform(get("/api/tickets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title")
                        .value("Application issue"));
    }

    @Test
    void getTicketByIdShouldReturn200() throws Exception {
        when(service.findById(1L)).thenReturn(sampleTicket());

        mockMvc.perform(get("/api/tickets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.requesterEmail")
                        .value("john@example.com"));
    }

    @Test
    void getTicketByIdShouldReturn404WhenNotFound()
            throws Exception {

        when(service.findById(99L))
                .thenThrow(new TicketNotFoundException(99L));

        mockMvc.perform(get("/api/tickets/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void createTicketShouldReturn201() throws Exception {
        SupportTicket ticket = sampleTicket();

        when(service.create(any(SupportTicket.class)))
                .thenReturn(ticket);

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ticket)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title")
                        .value("Application issue"));
    }

    @Test
    void createTicketShouldReturn400ForInvalidInput()
            throws Exception {

        String invalidJson = """
                {
                  "title": "",
                  "description": "Valid description",
                  "category": "SOFTWARE",
                  "priority": "HIGH",
                  "requesterName": "John",
                  "requesterEmail": "john@example.com"
                }
                """;

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").exists());

        verify(service, never()).create(any(SupportTicket.class));
    }

    @Test
    void updateTicketShouldReturn200() throws Exception {
        SupportTicket ticket = sampleTicket();

        when(service.update(eq(1L), any(SupportTicket.class)))
                .thenReturn(ticket);

        mockMvc.perform(put("/api/tickets/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ticket)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void assignTicketShouldReturn200() throws Exception {
        SupportTicket ticket = sampleTicket();
        ticket.setAssignedEngineer("David");

        when(service.assign(1L, "David")).thenReturn(ticket);

        mockMvc.perform(patch("/api/tickets/1/assign")
                        .param("engineer", "David"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignedEngineer")
                        .value("David"));
    }

    @Test
    void changeTicketStatusShouldReturn200() throws Exception {
        SupportTicket ticket = sampleTicket();
        ticket.setStatus(TicketStatus.RESOLVED);

        when(service.changeStatus(1L, TicketStatus.RESOLVED))
                .thenReturn(ticket);

        mockMvc.perform(patch("/api/tickets/1/status")
                        .param("value", "RESOLVED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));
    }

    @Test
    void deleteTicketShouldReturn204() throws Exception {
        doNothing().when(service).delete(1L);

        mockMvc.perform(delete("/api/tickets/1"))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }

    @Test
    void getCommentsShouldReturn200() throws Exception {
        TicketComment comment = sampleComment();

        when(service.comments(1L))
                .thenReturn(List.of(comment));

        mockMvc.perform(get("/api/tickets/1/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].comment")
                        .value("Issue is being investigated"));
    }

    @Test
    void addCommentShouldReturn201() throws Exception {
        TicketComment comment = sampleComment();

        when(service.addComment(eq(1L), any(TicketComment.class)))
                .thenReturn(comment);

        mockMvc.perform(post("/api/tickets/1/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(comment)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.author")
                        .value("Support Engineer"));
    }

    @Test
    void addCommentShouldReturn400ForInvalidInput()
            throws Exception {

        String invalidJson = """
                {
                  "comment": "",
                  "author": "John"
                }
                """;

        mockMvc.perform(post("/api/tickets/1/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.comment").exists());

        verify(service, never())
                .addComment(eq(1L), any(TicketComment.class));
    }

    @Test
    void dashboardShouldReturnAllCounts() throws Exception {
        when(service.total()).thenReturn(10L);
        when(service.count(TicketStatus.OPEN)).thenReturn(3L);
        when(service.count(TicketStatus.IN_PROGRESS)).thenReturn(2L);
        when(service.count(TicketStatus.RESOLVED)).thenReturn(4L);
        when(service.count(TicketStatus.CLOSED)).thenReturn(1L);

        mockMvc.perform(get("/api/tickets/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(10))
                .andExpect(jsonPath("$.open").value(3))
                .andExpect(jsonPath("$.inProgress").value(2))
                .andExpect(jsonPath("$.resolved").value(4))
                .andExpect(jsonPath("$.closed").value(1));
    }
}
