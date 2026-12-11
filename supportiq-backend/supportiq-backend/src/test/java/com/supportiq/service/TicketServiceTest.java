package com.supportiq.service;

import com.supportiq.entity.Ticket;
import com.supportiq.entity.User;
import com.supportiq.exception.ResourceNotFoundException;
import com.supportiq.repository.TicketRepository;
import com.supportiq.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    private static final Long USER_ID = 1L;
    private static final String ADMIN = "ADMIN";
    private static final String CUSTOMER = "CUSTOMER";

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TicketService ticketService;

    private Ticket sampleTicket() {
        return new Ticket(
                "Login issue",
                "Unable to login",
                "OPEN",
                "HIGH",
                "TECHNICAL"
        );
    }

    private User sampleUser() {
        return mock(User.class);
    }

    // CREATE

    @Test
    void createTicket_ShouldSaveTicketWithOpenStatusAndOwner() {
        Ticket ticket = sampleTicket();
        ticket.setStatus("CLOSED");
        User user = sampleUser();

        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(ticketRepository.save(ticket)).thenReturn(ticket);

        Ticket result = ticketService.createTicket(ticket, USER_ID, ADMIN);

        assertEquals("OPEN", result.getStatus());
        assertSame(user, result.getCreatedBy());
        verify(ticketRepository).save(ticket);
    }

    @Test
    void createTicket_ShouldRejectAgent() {
        assertThrows(
                AccessDeniedException.class,
                () -> ticketService.createTicket(sampleTicket(), USER_ID, "AGENT")
        );
        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    @Test
    void createTicket_ShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> ticketService.createTicket(sampleTicket(), USER_ID, CUSTOMER)
        );
        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    @Test
    void createTicket_ShouldThrowWhenPriorityIsNull() {
        Ticket ticket = sampleTicket();
    }
}