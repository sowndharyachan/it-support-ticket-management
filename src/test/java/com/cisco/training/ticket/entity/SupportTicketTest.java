
package com.cisco.training.ticket.entity;

import com.cisco.training.ticket.model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class SupportTicketTest {

    @Test
    void shouldSetAndGetAllFields() {
        SupportTicket ticket = new SupportTicket();

        LocalDateTime created = LocalDateTime.now();

        ticket.setId(10L);
        ticket.setTitle("Application issue");
        ticket.setDescription("Unable to access the application");
        ticket.setCategory(TicketCategory.SOFTWARE);
        ticket.setPriority(TicketPriority.HIGH);
        ticket.setStatus(TicketStatus.IN_PROGRESS);
        ticket.setRequesterName("John");
        ticket.setRequesterEmail("john@example.com");
        ticket.setAssignedEngineer("David");

        assertEquals(10L, ticket.getId());
        assertEquals("Application issue", ticket.getTitle());
        assertEquals("Unable to access the application",
                ticket.getDescription());
        assertEquals(TicketCategory.SOFTWARE, ticket.getCategory());
        assertEquals(TicketPriority.HIGH, ticket.getPriority());
        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());
        assertEquals("John", ticket.getRequesterName());
        assertEquals("john@example.com", ticket.getRequesterEmail());
        assertEquals("David", ticket.getAssignedEngineer());

        assertNull(ticket.getCreatedAt());
        assertNull(ticket.getUpdatedAt());
    }

    @Test
    void shouldHaveOpenStatusByDefault() {
        SupportTicket ticket = new SupportTicket();

        assertEquals(TicketStatus.OPEN, ticket.getStatus());
    }

    @Test
    void onCreateShouldSetTimestampsAndDefaultStatusWhenNull() {
        SupportTicket ticket = new SupportTicket();
        ticket.setStatus(null);

        LocalDateTime before = LocalDateTime.now();

        ticket.onCreate();

        LocalDateTime after = LocalDateTime.now();

        assertEquals(TicketStatus.OPEN, ticket.getStatus());
        assertNotNull(ticket.getCreatedAt());
        assertNotNull(ticket.getUpdatedAt());
        assertEquals(ticket.getCreatedAt(), ticket.getUpdatedAt());

        assertFalse(ticket.getCreatedAt().isBefore(before));
        assertFalse(ticket.getCreatedAt().isAfter(after));
    }

    @Test
    void onCreateShouldPreserveExistingStatus() {
        SupportTicket ticket = new SupportTicket();
        ticket.setStatus(TicketStatus.IN_PROGRESS);

        ticket.onCreate();

        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());
        assertNotNull(ticket.getCreatedAt());
        assertEquals(ticket.getCreatedAt(), ticket.getUpdatedAt());
    }

    @Test
    void onUpdateShouldRefreshUpdatedAt() throws InterruptedException {
        SupportTicket ticket = new SupportTicket();

        ticket.onCreate();

        LocalDateTime originalCreatedAt = ticket.getCreatedAt();
        LocalDateTime originalUpdatedAt = ticket.getUpdatedAt();

        Thread.sleep(10);

        LocalDateTime beforeUpdate = LocalDateTime.now();

        ticket.onUpdate();

        LocalDateTime afterUpdate = LocalDateTime.now();

        assertEquals(originalCreatedAt, ticket.getCreatedAt());
        assertNotNull(ticket.getUpdatedAt());
        assertTrue(ticket.getUpdatedAt().isAfter(originalUpdatedAt)
                || ticket.getUpdatedAt().equals(originalUpdatedAt));
        assertFalse(ticket.getUpdatedAt().isBefore(beforeUpdate));
        assertFalse(ticket.getUpdatedAt().isAfter(afterUpdate));
    }
}
