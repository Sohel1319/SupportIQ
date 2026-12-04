package com.supportiq.service;

import com.supportiq.entity.Ticket;
import com.supportiq.exception.ResourceNotFoundException;
import com.supportiq.repository.TicketRepository;
import org.springframework.stereotype.Service;
import com.supportiq.enums.TicketStatus;
import com.supportiq.enums.TicketPriority;
import com.supportiq.enums.TicketCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository){
        this.ticketRepository=ticketRepository;
    }


    public Ticket createTicket(Ticket ticket) {

        ticket.setStatus("OPEN");

        // Validate priority
        if (ticket.getPriority() == null || ticket.getPriority().isBlank()) {
            throw new IllegalArgumentException("Priority cannot be empty");
        }

        try {
            TicketPriority.valueOf(ticket.getPriority());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Invalid ticket priority: " + ticket.getPriority()
            );
        }

        // Validate category
        if (ticket.getCategory() == null || ticket.getCategory().isBlank()) {
            throw new IllegalArgumentException("Category cannot be empty");
        }

        try {
            TicketCategory.valueOf(ticket.getCategory());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Invalid ticket category: " + ticket.getCategory()
            );
        }

        return ticketRepository.save(ticket);
    }


    public List<Ticket>getAllTickets(){
        return  ticketRepository.findAll();
    }

    // Get tickets with pagination and sorting
    public Page<Ticket> getAllTickets(Pageable pageable) {
        return ticketRepository.findAll(pageable);
    }

    public List<Ticket> searchTickets(String title) {
        return ticketRepository.findByTitleContainingIgnoreCase(title);
    }

    public List<Ticket> filterByStatus(String status) {
        return ticketRepository.findByStatus(status);
    }

    public List<Ticket> filterByPriority(String priority) {
        return ticketRepository.findByPriority(priority);
    }

    public List<Ticket> filterByCategory(String category) {
        return ticketRepository.findByCategory(category);
    }


    public List<Ticket> filterTickets(
            String status,
            String priority,
            String category,
            String title) {

        return ticketRepository.filterTickets(
                status,
                priority,
                category,
                title
        );
    }

    // Combined filtering with pagination and sorting
    public Page<Ticket> filterTickets(
            String status,
            String priority,
            String category,
            String title,
            Pageable pageable) {

        return ticketRepository.filterTickets(
                status,
                priority,
                category,
                title,
                pageable
        );
    }



    public Ticket getTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Ticket not found with id: " + id));
    }

    public Ticket updateTicket(Long id, Ticket updatedTicket) {

        Ticket existingTicket = ticketRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Ticket not found with id: " + id));

        existingTicket.setTitle(updatedTicket.getTitle());
        existingTicket.setDescription(updatedTicket.getDescription());

// Validate priority
        if (updatedTicket.getPriority() != null) {
            try {
                TicketPriority.valueOf(updatedTicket.getPriority());
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException(
                        "Invalid ticket priority: " + updatedTicket.getPriority()
                );
            }

            existingTicket.setPriority(updatedTicket.getPriority());
        }

        // Update category
        if (updatedTicket.getCategory() != null) {
            try {
                TicketCategory.valueOf(updatedTicket.getCategory());
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException(
                        "Invalid ticket category: " + updatedTicket.getCategory()
                );
            }

            existingTicket.setCategory(updatedTicket.getCategory());
        }
        return ticketRepository.save(existingTicket);
    }


    public Ticket updateTicketStatus(Long id, String status) {

        Ticket existingTicket = ticketRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Ticket not found with id: " + id
                        ));

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException(
                    "Status cannot be empty"
            );
        }

        TicketStatus ticketStatus;

        try {
            ticketStatus = TicketStatus.valueOf(status);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Invalid ticket status: " + status
            );
        }

        existingTicket.setStatus(ticketStatus.name());

        return ticketRepository.save(existingTicket);
    }



    public void deleteTicket(Long id) {

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Ticket not found with id: " + id));

        ticketRepository.delete(ticket);
    }

}
