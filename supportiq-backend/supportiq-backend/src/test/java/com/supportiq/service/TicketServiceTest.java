
package com.supportiq.service;

import com.supportiq.entity.Ticket;
import com.supportiq.exception.ResourceNotFoundException;
import com.supportiq.repository.TicketRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private TicketService ticketService;

    // Helper method: creates a valid sample ticket
    private Ticket sampleTicket() {
        return new Ticket(
                "Login issue",
                "Unable to login",
                "OPEN",
                "HIGH",
                "TECHNICAL"
        );
    }

    // ==========================================
    // 1. CREATE TICKET TESTS
    // ==========================================

    @Test
    void createTicket_ShouldSaveTicketWithOpenStatus() {

        Ticket ticket = sampleTicket();
        ticket.setStatus("CLOSED");

        when(ticketRepository.save(ticket)).thenReturn(ticket);

        Ticket savedTicket = ticketService.createTicket(ticket);

        assertEquals("OPEN", savedTicket.getStatus());

        verify(ticketRepository).save(ticket);
    }

    @Test
    void createTicket_ShouldThrowException_WhenPriorityIsNull() {

        Ticket ticket = sampleTicket();
        ticket.setPriority(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.createTicket(ticket)
        );

        assertEquals("Priority cannot be empty", exception.getMessage());

        verify(ticketRepository, never()).save(ticket);
    }

    @Test
    void createTicket_ShouldThrowException_WhenPriorityIsBlank() {

        Ticket ticket = sampleTicket();
        ticket.setPriority(" ");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.createTicket(ticket)
        );

        assertEquals("Priority cannot be empty", exception.getMessage());

        verify(ticketRepository, never()).save(ticket);
    }

    @Test
    void createTicket_ShouldThrowException_WhenPriorityIsInvalid() {

        Ticket ticket = sampleTicket();
        ticket.setPriority("URGENT");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.createTicket(ticket)
        );

        assertEquals(
                "Invalid ticket priority: URGENT",
                exception.getMessage()
        );

        verify(ticketRepository, never()).save(ticket);
    }

    @Test
    void createTicket_ShouldThrowException_WhenCategoryIsNull() {

        Ticket ticket = sampleTicket();
        ticket.setCategory(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.createTicket(ticket)
        );

        assertEquals("Category cannot be empty", exception.getMessage());

        verify(ticketRepository, never()).save(ticket);
    }

    @Test
    void createTicket_ShouldThrowException_WhenCategoryIsBlank() {

        Ticket ticket = sampleTicket();
        ticket.setCategory(" ");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.createTicket(ticket)
        );

        assertEquals("Category cannot be empty", exception.getMessage());

        verify(ticketRepository, never()).save(ticket);
    }

    @Test
    void createTicket_ShouldThrowException_WhenCategoryIsInvalid() {

        Ticket ticket = sampleTicket();
        ticket.setCategory("NETWORK");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.createTicket(ticket)
        );

        assertEquals(
                "Invalid ticket category: NETWORK",
                exception.getMessage()
        );

        verify(ticketRepository, never()).save(ticket);
    }

    // ==========================================
    // 2. GET ALL TICKETS TESTS
    // ==========================================

    @Test
    void getAllTickets_ShouldReturnAllTickets() {

        List<Ticket> tickets = List.of(
                sampleTicket(),
                sampleTicket()
        );

        when(ticketRepository.findAll()).thenReturn(tickets);

        List<Ticket> result = ticketService.getAllTickets();

        assertEquals(2, result.size());
        assertEquals(tickets, result);

        verify(ticketRepository).findAll();
    }

    // ==========================================
    // 3. PAGINATION TEST
    // ==========================================

    @Test
    void getAllTickets_ShouldReturnPaginatedTickets() {

        Pageable pageable = PageRequest.of(0, 5);

        List<Ticket> tickets = List.of(
                sampleTicket(),
                sampleTicket()
        );

        Page<Ticket> expectedPage =
                new PageImpl<>(tickets, pageable, 2);

        when(ticketRepository.findAll(pageable))
                .thenReturn(expectedPage);

        Page<Ticket> result =
                ticketService.getAllTickets(pageable);

        assertEquals(2, result.getTotalElements());
        assertEquals(2, result.getContent().size());
        assertEquals(0, result.getNumber());

        verify(ticketRepository).findAll(pageable);
    }

    // ==========================================
    // 4. SEARCH AND FILTER TESTS
    // ==========================================

    @Test
    void searchTickets_ShouldReturnMatchingTickets() {

        List<Ticket> tickets = List.of(sampleTicket());

        when(ticketRepository.findByTitleContainingIgnoreCase("login"))
                .thenReturn(tickets);

        List<Ticket> result = ticketService.searchTickets("login");

        assertEquals(1, result.size());

        verify(ticketRepository)
                .findByTitleContainingIgnoreCase("login");
    }

    @Test
    void filterByStatus_ShouldReturnMatchingTickets() {

        List<Ticket> tickets = List.of(sampleTicket());

        when(ticketRepository.findByStatus("OPEN"))
                .thenReturn(tickets);

        List<Ticket> result = ticketService.filterByStatus("OPEN");

        assertEquals(1, result.size());

        verify(ticketRepository).findByStatus("OPEN");
    }

    @Test
    void filterByPriority_ShouldReturnMatchingTickets() {

        List<Ticket> tickets = List.of(sampleTicket());

        when(ticketRepository.findByPriority("HIGH"))
                .thenReturn(tickets);

        List<Ticket> result = ticketService.filterByPriority("HIGH");

        assertEquals(1, result.size());

        verify(ticketRepository).findByPriority("HIGH");
    }

    @Test
    void filterByCategory_ShouldReturnMatchingTickets() {

        List<Ticket> tickets = List.of(sampleTicket());

        when(ticketRepository.findByCategory("TECHNICAL"))
                .thenReturn(tickets);

        List<Ticket> result =
                ticketService.filterByCategory("TECHNICAL");

        assertEquals(1, result.size());

        verify(ticketRepository).findByCategory("TECHNICAL");
    }

    @Test
    void filterTickets_ShouldReturnMatchingTickets() {

        List<Ticket> tickets = List.of(sampleTicket());

        when(ticketRepository.filterTickets(
                "OPEN", "HIGH", "TECHNICAL", "login"
        )).thenReturn(tickets);

        List<Ticket> result = ticketService.filterTickets(
                "OPEN", "HIGH", "TECHNICAL", "login"
        );

        assertEquals(1, result.size());

        verify(ticketRepository).filterTickets(
                "OPEN", "HIGH", "TECHNICAL", "login"
        );
    }

    // ==========================================
    // 5. GET TICKET BY ID TESTS
    // ==========================================

    @Test
    void getTicketById_ShouldReturnTicket_WhenTicketExists() {

        Ticket ticket = sampleTicket();

        when(ticketRepository.findById(1L))
                .thenReturn(Optional.of(ticket));

        Ticket result = ticketService.getTicketById(1L);

        assertNotNull(result);
        assertEquals("Login issue", result.getTitle());

        verify(ticketRepository).findById(1L);
    }

    @Test
    void getTicketById_ShouldThrowException_WhenTicketDoesNotExist() {

        when(ticketRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> ticketService.getTicketById(99L)
        );

        assertEquals(
                "Ticket not found with id: 99",
                exception.getMessage()
        );
    }

    // ==========================================
    // 6. UPDATE TICKET TESTS
    // ==========================================

    @Test
    void updateTicket_ShouldUpdateExistingTicket() {

        Ticket existingTicket = sampleTicket();

        Ticket updatedTicket = new Ticket(
                "Updated login issue",
                "Updated description",
                null,
                "CRITICAL",
                "BILLING"
        );

        when(ticketRepository.findById(1L))
                .thenReturn(Optional.of(existingTicket));

        when(ticketRepository.save(existingTicket))
                .thenReturn(existingTicket);

        Ticket result =
                ticketService.updateTicket(1L, updatedTicket);

        assertEquals("Updated login issue", result.getTitle());
        assertEquals("Updated description", result.getDescription());
        assertEquals("CRITICAL", result.getPriority());
        assertEquals("BILLING", result.getCategory());

        verify(ticketRepository).save(existingTicket);
    }

    @Test
    void updateTicket_ShouldThrowException_WhenTicketDoesNotExist() {

        when(ticketRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> ticketService.updateTicket(99L, sampleTicket())
        );

        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    @Test
    void updateTicket_ShouldRejectInvalidPriority() {

        Ticket existingTicket = sampleTicket();

        Ticket updatedTicket = sampleTicket();
        updatedTicket.setPriority("URGENT");

        when(ticketRepository.findById(1L))
                .thenReturn(Optional.of(existingTicket));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.updateTicket(1L, updatedTicket)
        );

        assertEquals(
                "Invalid ticket priority: URGENT",
                exception.getMessage()
        );

        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    @Test
    void updateTicket_ShouldRejectInvalidCategory() {

        Ticket existingTicket = sampleTicket();

        Ticket updatedTicket = sampleTicket();
        updatedTicket.setCategory("NETWORK");

        when(ticketRepository.findById(1L))
                .thenReturn(Optional.of(existingTicket));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.updateTicket(1L, updatedTicket)
        );

        assertEquals(
                "Invalid ticket category: NETWORK",
                exception.getMessage()
        );

        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    // ==========================================
    // 7. UPDATE TICKET STATUS TESTS
    // ==========================================

    @Test
    void updateTicketStatus_ShouldUpdateStatus() {

        Ticket existingTicket = sampleTicket();

        when(ticketRepository.findById(1L))
                .thenReturn(Optional.of(existingTicket));

        when(ticketRepository.save(existingTicket))
                .thenReturn(existingTicket);

        Ticket result =
                ticketService.updateTicketStatus(1L, "RESOLVED");

        assertEquals("RESOLVED", result.getStatus());

        verify(ticketRepository).save(existingTicket);
    }

    @Test
    void updateTicketStatus_ShouldRejectBlankStatus() {

        Ticket existingTicket = sampleTicket();

        when(ticketRepository.findById(1L))
                .thenReturn(Optional.of(existingTicket));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.updateTicketStatus(1L, " ")
        );

        assertEquals("Status cannot be empty", exception.getMessage());

        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    @Test
    void updateTicketStatus_ShouldRejectInvalidStatus() {

        Ticket existingTicket = sampleTicket();

        when(ticketRepository.findById(1L))
                .thenReturn(Optional.of(existingTicket));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.updateTicketStatus(1L, "PENDING")
        );

        assertEquals(
                "Invalid ticket status: PENDING",
                exception.getMessage()
        );

        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    @Test
    void updateTicketStatus_ShouldThrowException_WhenTicketDoesNotExist() {

        when(ticketRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> ticketService.updateTicketStatus(99L, "RESOLVED")
        );

        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    // ==========================================
    // 8. DELETE TICKET TESTS
    // ==========================================

    @Test
    void deleteTicket_ShouldDeleteExistingTicket() {

        Ticket ticket = sampleTicket();

        when(ticketRepository.findById(1L))
                .thenReturn(Optional.of(ticket));

        ticketService.deleteTicket(1L);

        verify(ticketRepository).delete(ticket);
    }

    @Test
    void deleteTicket_ShouldThrowException_WhenTicketDoesNotExist() {

        when(ticketRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> ticketService.deleteTicket(99L)
        );

        verify(ticketRepository, never()).delete(any(Ticket.class));
    }
}
