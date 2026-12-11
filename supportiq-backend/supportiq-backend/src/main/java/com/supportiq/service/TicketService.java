
package com.supportiq.service;

import com.supportiq.entity.Ticket;
import com.supportiq.entity.User;
import com.supportiq.enums.TicketStatus;
import com.supportiq.enums.TicketPriority;
import com.supportiq.enums.TicketCategory;
import com.supportiq.exception.ResourceNotFoundException;
import com.supportiq.repository.TicketRepository;
import com.supportiq.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public TicketService(
            TicketRepository ticketRepository,
            UserRepository userRepository) {

        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    // CREATE TICKET
    public Ticket createTicket(Ticket ticket, Long userId, String role) {

        requireCustomerOrAdmin(role);

        ticket.setId(null);
        ticket.setStatus("OPEN");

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

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        ticket.setCreatedBy(user);

        return ticketRepository.save(ticket);
    }

    // GET ALL TICKETS
    public List<Ticket> getAllTickets(Long userId, String role) {

        if ("ADMIN".equals(role)) {
            return ticketRepository.findAll();
        }

        requireCustomer(role);
        return ticketRepository.findByCreatedBy_Id(userId);
    }

    // PAGINATION AND SORTING
    public Page<Ticket> getAllTickets(
            Long userId, String role, Pageable pageable) {

        if ("ADMIN".equals(role)) {
            return ticketRepository.findAll(pageable);
        }

        requireCustomer(role);
        return ticketRepository.findByCreatedBy_Id(userId, pageable);
    }

    // SEARCH
    public List<Ticket> searchTickets(
            String title, Long userId, String role) {

        if ("ADMIN".equals(role)) {
            return ticketRepository.findByTitleContainingIgnoreCase(title);
        }

        requireCustomer(role);

        return ticketRepository
                .findByCreatedBy_IdAndTitleContainingIgnoreCase(userId, title);
    }

    // FILTER BY STATUS
    public List<Ticket> filterByStatus(
            String status, Long userId, String role) {

        if ("ADMIN".equals(role)) {
            return ticketRepository.findByStatus(status);
        }

        requireCustomer(role);

        return ticketRepository.findByCreatedBy_IdAndStatus(userId, status);
    }

    // FILTER BY PRIORITY
    public List<Ticket> filterByPriority(
            String priority, Long userId, String role) {

        if ("ADMIN".equals(role)) {
            return ticketRepository.findByPriority(priority);
        }

        requireCustomer(role);

        return ticketRepository.findByCreatedBy_IdAndPriority(userId, priority);
    }

    // FILTER BY CATEGORY
    public List<Ticket> filterByCategory(
            String category, Long userId, String role) {

        if ("ADMIN".equals(role)) {
            return ticketRepository.findByCategory(category);
        }

        requireCustomer(role);

        return ticketRepository.findByCreatedBy_IdAndCategory(userId, category);
    }

    // COMBINED FILTERING
    public List<Ticket> filterTickets(
            String status,
            String priority,
            String category,
            String title,
            Long userId,
            String role) {

        if ("ADMIN".equals(role)) {
            return ticketRepository.filterTickets(
                    status, priority, category, title
            );
        }

        requireCustomer(role);

        return ticketRepository.filterTicketsByOwner(
                userId, status, priority, category, title
        );
    }

    // COMBINED FILTERING WITH PAGINATION
    public Page<Ticket> filterTickets(
            String status,
            String priority,
            String category,
            String title,
            Pageable pageable,
            Long userId,
            String role) {

        if ("ADMIN".equals(role)) {
            return ticketRepository.filterTickets(
                    status, priority, category, title, pageable
            );
        }

        requireCustomer(role);

        return ticketRepository.filterTicketsByOwner(
                userId, status, priority, category, title, pageable
        );
    }

    // GET TICKET BY ID
    public Ticket getTicketById(Long id, Long userId, String role) {
        return findAccessibleTicket(id, userId, role);
    }

    // UPDATE TICKET
    public Ticket updateTicket(
            Long id, Ticket updatedTicket, Long userId, String role) {

        Ticket existingTicket = findAccessibleTicket(id, userId, role);

        existingTicket.setTitle(updatedTicket.getTitle());
        existingTicket.setDescription(updatedTicket.getDescription());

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

    // UPDATE TICKET STATUS — ADMIN ONLY
    public Ticket updateTicketStatus(
            Long id, String status, Long userId, String role) {

        if (!"ADMIN".equals(role)) {
            throw new AccessDeniedException(
                    "Only administrators can change ticket status"
            );
        }

        Ticket existingTicket = findAccessibleTicket(id, userId, role);

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Status cannot be empty");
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

    // DELETE TICKET
    public void deleteTicket(Long id, Long userId, String role) {

        Ticket ticket = findAccessibleTicket(id, userId, role);

        ticketRepository.delete(ticket);
    }

    // FIND TICKET WITH OWNERSHIP CHECK
    private Ticket findAccessibleTicket(
            Long id, Long userId, String role) {

        if ("ADMIN".equals(role)) {
            return ticketRepository.findById(id)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Ticket not found with id: " + id
                            ));
        }

        requireCustomer(role);

        return ticketRepository.findByIdAndCreatedBy_Id(id, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Ticket not found with id: " + id
                        ));
    }

    // ROLE VALIDATION
    private void requireCustomer(String role) {
        if (!"CUSTOMER".equals(role)) {
            throw new AccessDeniedException(
                    "You are not authorized to access tickets"
            );
        }
    }

    private void requireCustomerOrAdmin(String role) {
        if (!"CUSTOMER".equals(role) && !"ADMIN".equals(role)) {
            throw new AccessDeniedException(
                    "You are not authorized to create tickets"
            );
        }
    }
}
