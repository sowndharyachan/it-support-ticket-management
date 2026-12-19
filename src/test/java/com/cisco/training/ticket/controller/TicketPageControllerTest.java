
package com.cisco.training.ticket.controller;

import com.cisco.training.ticket.entity.SupportTicket;
import com.cisco.training.ticket.model.*;
import com.cisco.training.ticket.service.TicketService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TicketPageController.class)
class TicketPageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TicketService service;

    private SupportTicket sampleTicket() {
        SupportTicket ticket = new SupportTicket();
        ticket.setId(1L);
        ticket.setTitle("Laptop not working");
        ticket.setDescription("Laptop is not starting properly");
        ticket.setRequesterName("John");
        ticket.setRequesterEmail("john@gmail.com");
        ticket.setCategory(TicketCategory.HARDWARE);
        ticket.setPriority(TicketPriority.HIGH);
        ticket.setStatus(TicketStatus.OPEN);
        return ticket;
    }

    private Page<SupportTicket> samplePage() {
        return new PageImpl<>(
                List.of(sampleTicket()),
                PageRequest.of(0, 5),
                1
        );
    }

    private SupportTicket validInput() {
        SupportTicket ticket = sampleTicket();
        ticket.setId(null);
        return ticket;
    }

    @Test
    void homePageShouldLoadSuccessfully() throws Exception {

        when(service.searchAndFilter(
                any(), any(), any(), any(), anyInt()
        )).thenReturn(samplePage());

        when(service.total()).thenReturn(1L);
        when(service.count(any())).thenReturn(1L);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("tickets"))
                .andExpect(model().attributeExists(
                        "tickets", "ticketPage", "ticket",
                        "total", "open", "inProgress",
                        "resolved", "closed"
                ));

        verify(service).searchAndFilter(
                null, null, null, null, 0
        );
    }

    @Test
    void homePageShouldSupportSearchAndFilters() throws Exception {

        when(service.searchAndFilter(
                any(), any(), any(), any(), anyInt()
        )).thenReturn(samplePage());

        when(service.total()).thenReturn(1L);
        when(service.count(any())).thenReturn(1L);

        mockMvc.perform(get("/")
                        .param("search", "laptop")
                        .param("status", "OPEN")
                        .param("priority", "HIGH")
                        .param("category", "HARDWARE"))
                .andExpect(status().isOk())
                .andExpect(view().name("tickets"))
                .andExpect(model().attribute("filterSearch", "laptop"));

        verify(service).searchAndFilter(
                "laptop",
                TicketStatus.OPEN,
                TicketPriority.HIGH,
                TicketCategory.HARDWARE,
                0
        );
    }

    @Test
    void homePageShouldHandleNegativePage() throws Exception {

        when(service.searchAndFilter(
                any(), any(), any(), any(), anyInt()
        )).thenReturn(samplePage());

        when(service.total()).thenReturn(1L);
        when(service.count(any())).thenReturn(1L);

        mockMvc.perform(get("/").param("page", "-2"))
                .andExpect(status().isOk());

        verify(service).searchAndFilter(
                null, null, null, null, 0
        );
    }


    @Test
    void createTicketShouldRedirectSuccessfully() throws Exception {

        mockMvc.perform(post("/tickets")
                        .param("title", "Laptop not working")
                        .param("description", "Laptop is not starting properly")
                        .param("requesterName", "John")
                        .param("requesterEmail", "john@gmail.com")
                        .param("category", "HARDWARE")
                        .param("priority", "HIGH"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(service).create(any(SupportTicket.class));
    }

    @Test
    void createTicketShouldShowValidationErrors() throws Exception {
        when(service.searchAndFilter(
                any(), any(), any(), any(), anyInt()
        )).thenReturn(samplePage());
        when(service.total()).thenReturn(0L);
        when(service.count(any())).thenReturn(0L);

        mockMvc.perform(post("/tickets")
                        .param("title", "")
                        .param("description", "")
                        .param("requesterName", "")
                        .param("requesterEmail", "invalid-email")
                        .param("category", "")
                        .param("priority", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("tickets"))
                .andExpect(model().attributeHasFieldErrors(
                        "ticket", "title", "description",
                        "requesterName", "requesterEmail",
                        "category", "priority"
                ));

        verify(service, never()).create(any());
    }

    @Test
    void createTicketShouldHandleDuplicate() throws Exception {

        doThrow(new IllegalArgumentException("Duplicate ticket"))
                .when(service).create(any(SupportTicket.class));

        when(service.searchAndFilter(
                any(), any(), any(), any(), anyInt()
        )).thenReturn(samplePage());

        when(service.total()).thenReturn(0L);
        when(service.count(any())).thenReturn(0L);

        mockMvc.perform(post("/tickets")
                        .param("title", "Laptop not working")
                        .param("description", "Laptop is not starting properly")
                        .param("requesterName", "John")
                        .param("requesterEmail", "john@gmail.com")
                        .param("category", "HARDWARE")
                        .param("priority", "HIGH"))
                .andExpect(status().isOk())
                .andExpect(view().name("tickets"))
                .andExpect(model().attributeHasErrors("ticket"));

        verify(service).create(any(SupportTicket.class));

        verify(service).searchAndFilter(
                isNull(), isNull(), isNull(), isNull(), eq(0)
        );
    }

    @Test
    void updateStatusShouldRedirectSuccessfully() throws Exception {

        mockMvc.perform(post("/tickets/1/status")
                        .param("status", "RESOLVED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(service).changeStatus(1L, TicketStatus.RESOLVED);
    }

    @Test
    void assignTicketShouldRedirectSuccessfully() throws Exception {

        mockMvc.perform(post("/tickets/1/assign")
                        .param("engineer", "David"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(service).assign(1L, "David");
    }

    @Test
    void deleteTicketShouldRedirectSuccessfully() throws Exception {

        mockMvc.perform(post("/tickets/1/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(service).delete(1L);
    }

    @Test
    void editPageShouldLoadSuccessfully() throws Exception {

        when(service.findById(1L)).thenReturn(sampleTicket());

        mockMvc.perform(get("/tickets/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("edit-ticket"))
                .andExpect(model().attributeExists("ticket"));

        verify(service).findById(1L);
    }

    @Test
    void updateTicketShouldRedirectSuccessfully() throws Exception {

        mockMvc.perform(post("/tickets/1/edit")
                        .param("title", "Updated laptop issue")
                        .param("description", "Laptop is not starting after restart")
                        .param("requesterName", "John")
                        .param("requesterEmail", "john@gmail.com")
                        .param("category", "HARDWARE")
                        .param("priority", "MEDIUM"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(service).update(eq(1L), any(SupportTicket.class));
    }
    @Test
    void homePageShouldCorrectInvalidPageNumber() throws Exception {

        Page<SupportTicket> invalidPage = new PageImpl<>(
                List.of(),
                PageRequest.of(10, 5),
                50
        );

        Page<SupportTicket> correctedPage = new PageImpl<>(
                List.of(sampleTicket()),
                PageRequest.of(9, 5),
                50
        );

        when(service.searchAndFilter(
                any(), any(), any(), any(), anyInt()
        )).thenReturn(invalidPage, correctedPage);

        when(service.total()).thenReturn(1L);
        when(service.count(any())).thenReturn(1L);

        mockMvc.perform(get("/").param("page", "10"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("currentPage", 9));

        verify(service, times(2)).searchAndFilter(
                isNull(), isNull(), isNull(), isNull(), anyInt()
        );
    }
    @Test
    void updateTicketShouldShowValidationErrors() throws Exception {

        mockMvc.perform(post("/tickets/1/edit")
                        .param("title", "")
                        .param("description", "")
                        .param("requesterName", "")
                        .param("requesterEmail", "invalid")
                        .param("category", "")
                        .param("priority", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("edit-ticket"))
                .andExpect(model().attributeHasErrors("ticket"));

        verify(service, never()).update(anyLong(), any());
    }

    @Test
    void updateTicketShouldHandleDuplicate() throws Exception {

        doThrow(new IllegalArgumentException("Duplicate ticket"))
                .when(service).update(eq(1L), any(SupportTicket.class));

        mockMvc.perform(post("/tickets/1/edit")
                        .param("title", "Updated laptop issue")
                        .param("description", "Laptop is not starting after restart")
                        .param("requesterName", "John")
                        .param("requesterEmail", "john@gmail.com")
                        .param("category", "HARDWARE")
                        .param("priority", "MEDIUM"))
                .andExpect(status().isOk())
                .andExpect(view().name("edit-ticket"))
                .andExpect(model().attributeHasErrors("ticket"));

        verify(service).update(eq(1L), any(SupportTicket.class));
    }
}
