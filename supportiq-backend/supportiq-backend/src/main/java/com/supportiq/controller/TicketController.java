
package com.supportiq.controller;

import com.supportiq.entity.Ticket;
import com.supportiq.service.TicketService;

import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // Create a ticket
    @PostMapping
    public Ticket createTicket(
            @RequestBody Ticket ticket,
            @AuthenticationPrincipal Jwt jwt) {

        return ticketService.createTicket(
                ticket,
                getUserId(jwt),
                getRole(jwt)
        );
    }

    // Get all tickets with pagination and sorting
    @GetMapping
    public Page<Ticket> getAllTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @AuthenticationPrincipal Jwt jwt) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        if (!List.of(
                "id", "title", "status", "priority", "category"
        ).contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sorting field: " + sortBy
            );
        }

        if (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc")) {
            throw new IllegalArgumentException(
                    "Invalid sorting direction. Use asc or desc"
            );
        }

        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return ticketService.getAllTickets(
                getUserId(jwt),
                getRole(jwt),
                pageable
        );
    }

    // Search tickets by title
    @GetMapping("/search")
    public List<Ticket> searchTickets(
            @RequestParam String title,
            @AuthenticationPrincipal Jwt jwt) {

        return ticketService.searchTickets(
                title,
                getUserId(jwt),
                getRole(jwt)
        );
    }

    // Filter tickets by status
    @GetMapping("/filter/status")
    public List<Ticket> filterByStatus(
            @RequestParam String status,
            @AuthenticationPrincipal Jwt jwt) {

        return ticketService.filterByStatus(
                status,
                getUserId(jwt),
                getRole(jwt)
        );
    }

    // Filter tickets by priority
    @GetMapping("/filter/priority")
    public List<Ticket> filterByPriority(
            @RequestParam String priority,
            @AuthenticationPrincipal Jwt jwt) {

        return ticketService.filterByPriority(
                priority,
                getUserId(jwt),
                getRole(jwt)
        );
    }

    // Filter tickets by category
    @GetMapping("/filter/category")
    public List<Ticket> filterByCategory(
            @RequestParam String category,
            @AuthenticationPrincipal Jwt jwt) {

        return ticketService.filterByCategory(
                category,
                getUserId(jwt),
                getRole(jwt)
        );
    }

    // Combined ticket filtering
    @GetMapping("/filter")
    public List<Ticket> filterTickets(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String title,
            @AuthenticationPrincipal Jwt jwt) {

        return ticketService.filterTickets(
                status,
                priority,
                category,
                title,
                getUserId(jwt),
                getRole(jwt)
        );
    }

    // Combined filtering with pagination and sorting
    @GetMapping("/filter/page")
    public Page<Ticket> filterTicketsWithPagination(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @AuthenticationPrincipal Jwt jwt) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        if (!List.of(
                "id", "title", "status", "priority", "category"
        ).contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sorting field: " + sortBy
            );
        }

        if (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc")) {
            throw new IllegalArgumentException(
                    "Invalid sorting direction. Use asc or desc"
            );
        }

        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return ticketService.filterTickets(
                status,
                priority,
                category,
                title,
                pageable,
                getUserId(jwt),
                getRole(jwt)
        );
    }

    // Get a ticket by ID
    @GetMapping("/{id}")
    public Ticket getTicketById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        return ticketService.getTicketById(
                id,
                getUserId(jwt),
                getRole(jwt)
        );
    }

    // Update ticket details
    @PutMapping("/{id}")
    public Ticket updateTicket(
            @PathVariable Long id,
            @RequestBody Ticket ticket,
            @AuthenticationPrincipal Jwt jwt) {

        return ticketService.updateTicket(
                id,
                ticket,
                getUserId(jwt),
                getRole(jwt)
        );
    }

    // Update ticket status
    @PatchMapping("/{id}/status")
    public Ticket updateTicketStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal Jwt jwt) {

        String status = request.get("status");

        return ticketService.updateTicketStatus(
                id,
                status,
                getUserId(jwt),
                getRole(jwt)
        );
    }

    // Delete a ticket
    @DeleteMapping("/{id}")
    public String deleteTicket(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        ticketService.deleteTicket(
                id,
                getUserId(jwt),
                getRole(jwt)
        );

        return "Ticket deleted successfully";
    }

    // Extract authenticated user ID from JWT
    private Long getUserId(Jwt jwt) {

        Object claim = jwt.getClaim("userId");

        if (claim instanceof Number number) {
            return number.longValue();
        }

        throw new IllegalStateException(
                "Invalid JWT userId claim"
        );
    }

    // Extract authenticated user role from JWT
    private String getRole(Jwt jwt) {
        return jwt.getClaimAsString("role");
    }
}
