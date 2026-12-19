
package com.cisco.training.ticket.service;

import com.cisco.training.ticket.entity.SupportTicket;
import com.cisco.training.ticket.entity.TicketComment;
import com.cisco.training.ticket.exception.TicketNotFoundException;
import com.cisco.training.ticket.model.TicketCategory;
import com.cisco.training.ticket.model.TicketPriority;
import com.cisco.training.ticket.model.TicketStatus;
import com.cisco.training.ticket.repository.TicketCommentRepository;
import com.cisco.training.ticket.repository.TicketRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository tickets;

    @Mock
    private TicketCommentRepository comments;

    @InjectMocks
    private TicketService ticketService;

    private SupportTicket createSampleTicket() {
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

    private SupportTicket createInputTicket() {
        SupportTicket ticket = new SupportTicket();
        ticket.setTitle("Updated laptop issue");
        ticket.setDescription("Laptop is not starting after restart");
        ticket.setRequesterName("John");
        ticket.setRequesterEmail("john@gmail.com");
        ticket.setCategory(TicketCategory.HARDWARE);
        ticket.setPriority(TicketPriority.MEDIUM);
        return ticket;
    }

    @Test
    void createTicketSuccessfully() {
        SupportTicket ticket = createSampleTicket();

        when(tickets.existsDuplicate(anyString(), anyString(),
                anyString(), isNull())).thenReturn(false);

        when(tickets.save(any(SupportTicket.class))).thenReturn(ticket);

        SupportTicket result = ticketService.create(ticket);

        assertNotNull(result);
        assertEquals(TicketStatus.OPEN, result.getStatus());

        verify(tickets).save(ticket);
    }

    @Test
    void createTicketShouldTrimInput() {
        SupportTicket ticket = createSampleTicket();
        ticket.setTitle("  Laptop not working  ");
        ticket.setRequesterEmail("  john@gmail.com  ");
        ticket.setDescription("  Laptop is not starting properly  ");

        when(tickets.existsDuplicate(anyString(), anyString(),
                anyString(), isNull())).thenReturn(false);

        when(tickets.save(any(SupportTicket.class))).thenReturn(ticket);

        ticketService.create(ticket);

        assertEquals("Laptop not working", ticket.getTitle());
        assertEquals("john@gmail.com", ticket.getRequesterEmail());
        assertEquals("Laptop is not starting properly",
                ticket.getDescription());
    }

    @Test
    void createTicketShouldRejectDuplicate() {
        SupportTicket ticket = createSampleTicket();

        when(tickets.existsDuplicate(anyString(), anyString(),
                anyString(), isNull())).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> ticketService.create(ticket));

        verify(tickets, never()).save(any());
    }

    @Test
    void findTicketByIdSuccessfully() {
        SupportTicket ticket = createSampleTicket();

        when(tickets.findById(1L)).thenReturn(Optional.of(ticket));

        SupportTicket result = ticketService.findById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Laptop not working", result.getTitle());
    }

    @Test
    void findTicketByIdShouldThrowExceptionWhenNotFound() {
        when(tickets.findById(100L)).thenReturn(Optional.empty());

        assertThrows(TicketNotFoundException.class,
                () -> ticketService.findById(100L));
    }

    @Test
    void updateTicketSuccessfully() {
        SupportTicket existing = createSampleTicket();
        SupportTicket input = createInputTicket();

        when(tickets.findById(1L)).thenReturn(Optional.of(existing));

        when(tickets.existsDuplicate(anyString(), anyString(),
                anyString(), eq(1L))).thenReturn(false);

        when(tickets.save(any(SupportTicket.class))).thenReturn(existing);

        SupportTicket result = ticketService.update(1L, input);

        assertEquals("Updated laptop issue", result.getTitle());
        assertEquals(TicketPriority.MEDIUM, result.getPriority());

        verify(tickets).save(existing);
    }

    @Test
    void updateTicketShouldRejectDuplicate() {
        SupportTicket existing = createSampleTicket();
        SupportTicket input = createInputTicket();

        when(tickets.findById(1L)).thenReturn(Optional.of(existing));

        when(tickets.existsDuplicate(anyString(), anyString(),
                anyString(), eq(1L))).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> ticketService.update(1L, input));

        verify(tickets, never()).save(any());
    }

    @Test
    void assignEngineerSuccessfully() {
        SupportTicket ticket = createSampleTicket();

        when(tickets.findById(1L)).thenReturn(Optional.of(ticket));
        when(tickets.save(any(SupportTicket.class))).thenReturn(ticket);

        SupportTicket result = ticketService.assign(1L, "  David  ");

        assertEquals("David", result.getAssignedEngineer());
        verify(tickets).save(ticket);
    }

    @Test
    void assignEngineerShouldRejectBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> ticketService.assign(1L, "  "));

        verify(tickets, never()).save(any());
    }

    @Test
    void assignEngineerShouldRejectLongName() {
        String engineer = "A".repeat(81);

        assertThrows(IllegalArgumentException.class,
                () -> ticketService.assign(1L, engineer));

        verify(tickets, never()).save(any());
    }

    @Test
    void changeTicketStatusSuccessfully() {
        SupportTicket ticket = createSampleTicket();

        when(tickets.findById(1L)).thenReturn(Optional.of(ticket));
        when(tickets.save(any(SupportTicket.class))).thenReturn(ticket);

        SupportTicket result =
                ticketService.changeStatus(1L, TicketStatus.RESOLVED);

        assertEquals(TicketStatus.RESOLVED, result.getStatus());
        verify(tickets).save(ticket);
    }

    @Test
    void changeTicketStatusShouldRejectNullStatus() {
        assertThrows(IllegalArgumentException.class,
                () -> ticketService.changeStatus(1L, null));

        verify(tickets, never()).save(any());
    }

    @Test
    void deleteTicketSuccessfully() {
        SupportTicket ticket = createSampleTicket();

        when(tickets.findById(1L)).thenReturn(Optional.of(ticket));

        ticketService.delete(1L);

        verify(tickets).delete(ticket);
    }

    @Test
    void searchAndFilterShouldUsePagination() {
        SupportTicket ticket = createSampleTicket();

        Page<SupportTicket> expectedPage =
                new PageImpl<>(List.of(ticket));

        when(tickets.searchAndFilter(
                eq("laptop"),
                eq(TicketStatus.OPEN),
                eq(TicketPriority.HIGH),
                eq(TicketCategory.HARDWARE),
                any(Pageable.class)
        )).thenReturn(expectedPage);

        Page<SupportTicket> result = ticketService.searchAndFilter(
                " laptop ",
                TicketStatus.OPEN,
                TicketPriority.HIGH,
                TicketCategory.HARDWARE,
                0
        );

        assertEquals(1, result.getTotalElements());

        ArgumentCaptor<Pageable> captor =
                ArgumentCaptor.forClass(Pageable.class);

        verify(tickets).searchAndFilter(
                eq("laptop"),
                eq(TicketStatus.OPEN),
                eq(TicketPriority.HIGH),
                eq(TicketCategory.HARDWARE),
                captor.capture()
        );

        assertEquals(0, captor.getValue().getPageNumber());
        assertEquals(5, captor.getValue().getPageSize());
    }

    @Test
    void searchAndFilterShouldHandleNegativePageNumber() {
        when(tickets.searchAndFilter(
                isNull(), isNull(), isNull(), isNull(),
                any(Pageable.class)
        )).thenReturn(Page.empty());

        ticketService.searchAndFilter(null, null, null, null, -1);

        ArgumentCaptor<Pageable> captor =
                ArgumentCaptor.forClass(Pageable.class);

        verify(tickets).searchAndFilter(
                isNull(), isNull(), isNull(), isNull(),
                captor.capture()
        );

        assertEquals(0, captor.getValue().getPageNumber());
    }

    @Test
    void addCommentSuccessfully() {
        SupportTicket ticket = createSampleTicket();
        TicketComment comment = new TicketComment();

        when(tickets.findById(1L)).thenReturn(Optional.of(ticket));
        when(comments.save(any(TicketComment.class)))
                .thenReturn(comment);

        TicketComment result =
                ticketService.addComment(1L, comment);

        assertNotNull(result);
        assertEquals(ticket, comment.getTicket());

        verify(comments).save(comment);
    }

    @Test
    void getCommentsSuccessfully() {
        SupportTicket ticket = createSampleTicket();
        List<TicketComment> commentList = List.of(new TicketComment());

        when(tickets.findById(1L)).thenReturn(Optional.of(ticket));
        when(comments.findByTicketIdOrderByCreatedAtDesc(1L))
                .thenReturn(commentList);

        List<TicketComment> result = ticketService.comments(1L);

        assertEquals(1, result.size());
    }

    @Test
    void countTicketsByStatus() {
        when(tickets.countByStatus(TicketStatus.OPEN)).thenReturn(3L);

        long result = ticketService.count(TicketStatus.OPEN);

        assertEquals(3L, result);
    }
    @Test
    void findAllTicketsSuccessfully() {
        List<SupportTicket> ticketList = List.of(createSampleTicket());

        when(tickets.findAll(any(Sort.class))).thenReturn(ticketList);

        List<SupportTicket> result = ticketService.findAll();

        assertEquals(1, result.size());
        assertEquals("Laptop not working", result.get(0).getTitle());

        ArgumentCaptor<Sort> captor = ArgumentCaptor.forClass(Sort.class);
        verify(tickets).findAll(captor.capture());

        assertTrue(captor.getValue().getOrderFor("createdAt").isDescending());
    }
    @Test
    void getCommentsShouldThrowExceptionWhenTicketNotFound() {
        when(tickets.findById(100L)).thenReturn(Optional.empty());

        assertThrows(TicketNotFoundException.class,
                () -> ticketService.comments(100L));

        verify(comments, never()).findByTicketIdOrderByCreatedAtDesc(anyLong());
    }
    @Test
    void addCommentShouldThrowExceptionWhenTicketNotFound() {
        when(tickets.findById(100L)).thenReturn(Optional.empty());

        assertThrows(TicketNotFoundException.class,
                () -> ticketService.addComment(100L, new TicketComment()));

        verify(comments, never()).save(any());
    }
    @Test
    void changeStatusShouldThrowExceptionWhenTicketNotFound() {
        when(tickets.findById(100L)).thenReturn(Optional.empty());

        assertThrows(TicketNotFoundException.class,
                () -> ticketService.changeStatus(100L, TicketStatus.RESOLVED));

        verify(tickets, never()).save(any());
    }
    @Test
    void assignEngineerShouldThrowExceptionWhenTicketNotFound() {
        when(tickets.findById(100L)).thenReturn(Optional.empty());

        assertThrows(TicketNotFoundException.class,
                () -> ticketService.assign(100L, "David"));

        verify(tickets, never()).save(any());
    }
    @Test
    void updateTicketShouldThrowExceptionWhenNotFound() {
        when(tickets.findById(100L)).thenReturn(Optional.empty());

        assertThrows(TicketNotFoundException.class,
                () -> ticketService.update(100L, createInputTicket()));

        verify(tickets, never()).save(any());
    }
    @Test
    void countTotalTickets() {
        when(tickets.count()).thenReturn(10L);

        long result = ticketService.total();

        assertEquals(10L, result);
    }
}
