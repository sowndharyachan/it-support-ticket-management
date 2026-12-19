
package com.cisco.training.ticket.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TicketCommentTest {

    @Test
    void shouldSetAndGetComment() {
        TicketComment ticketComment = new TicketComment();

        ticketComment.setComment("Application is not working");

        assertEquals("Application is not working",
                ticketComment.getComment());
    }

    @Test
    void shouldSetAndGetAuthor() {
        TicketComment ticketComment = new TicketComment();

        ticketComment.setAuthor("John");

        assertEquals("John", ticketComment.getAuthor());
    }

    @Test
    void shouldSetAndGetTicket() {
        TicketComment ticketComment = new TicketComment();
        SupportTicket ticket = new SupportTicket();

        ticketComment.setTicket(ticket);

        assertSame(ticket, ticketComment.getTicket());
    }

    @Test
    void shouldReturnNullForUninitializedFields() {
        TicketComment ticketComment = new TicketComment();

        assertNull(ticketComment.getId());
        assertNull(ticketComment.getComment());
        assertNull(ticketComment.getAuthor());
        assertNull(ticketComment.getTicket());
        assertNull(ticketComment.getCreatedAt());
    }

    @Test
    void onCreateShouldSetCreatedAt() {
        TicketComment ticketComment = new TicketComment();

        LocalDateTime before = LocalDateTime.now();

        ticketComment.onCreate();

        LocalDateTime after = LocalDateTime.now();

        assertNotNull(ticketComment.getCreatedAt());
        assertFalse(ticketComment.getCreatedAt().isBefore(before));
        assertFalse(ticketComment.getCreatedAt().isAfter(after));
    }
}
