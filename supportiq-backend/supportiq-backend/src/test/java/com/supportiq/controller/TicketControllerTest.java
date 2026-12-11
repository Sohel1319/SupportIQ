
package com.supportiq.controller;

import com.supportiq.entity.Ticket;
import com.supportiq.exception.GlobalExceptionHandler;
import com.supportiq.exception.ResourceNotFoundException;
import com.supportiq.service.TicketService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.core.MethodParameter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TicketControllerTest {

    private static final Long USER_ID = 1L;
    private static final String ADMIN = "ADMIN";

    @Mock
    private TicketService ticketService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        TicketController ticketController =
                new TicketController(ticketService);

        HandlerMethodArgumentResolver jwtResolver =
                new HandlerMethodArgumentResolver() {

                    @Override
                    public boolean supportsParameter(
                            MethodParameter parameter) {

                        return parameter.getParameterType().equals(Jwt.class)
                                && parameter.hasParameterAnnotation(
                                AuthenticationPrincipal.class
                        );
                    }

                    @Override
                    public Object resolveArgument(
                            MethodParameter parameter,
                            ModelAndViewContainer mavContainer,
                            NativeWebRequest webRequest,
                            WebDataBinderFactory binderFactory) {

                        Instant now = Instant.now();

                        return Jwt.withTokenValue("test-token")
                                .header("alg", "none")
                                .issuedAt(now)
                                .expiresAt(now.plusSeconds(300))
                                .claim("userId", USER_ID)
                                .claim("role", ADMIN)
                                .build();
                    }
                };

        mockMvc = MockMvcBuilders
                .standaloneSetup(ticketController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(jwtResolver)
                .build();
    }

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
    void createTicket_ShouldReturnCreatedTicket() throws Exception {

        Ticket ticket = sampleTicket();

        when(ticketService.createTicket(
                any(Ticket.class),
                eq(USER_ID),
                eq(ADMIN)
        )).thenReturn(ticket);

        String requestJson = """
                {
                    "title": "Login issue",
                    "description": "Unable to login",
                    "priority": "HIGH",
                    "category": "TECHNICAL"
                }
                """;

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Login issue"))
                .andExpect(jsonPath("$.description").value("Unable to login"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.category").value("TECHNICAL"));

        verify(ticketService).createTicket(
                any(Ticket.class),
                eq(USER_ID),
                eq(ADMIN)
        );
    }

    @Test
    void createTicket_ShouldReturnBadRequest_WhenPriorityIsInvalid()
            throws Exception {

        when(ticketService.createTicket(
                any(Ticket.class),
                eq(USER_ID),
                eq(ADMIN)
        )).thenThrow(new IllegalArgumentException(
                "Invalid ticket priority: URGENT"
        ));

        String requestJson = """
                {
                    "title": "Login issue",
                    "description": "Unable to login",
                    "priority": "URGENT",
                    "category": "TECHNICAL"
                }
                """;

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Invalid ticket priority: URGENT"));
    }

    // ==========================================
    // 2. GET ALL TICKETS / PAGINATION TESTS
    // ==========================================

    @Test
    void getAllTickets_ShouldReturnPaginatedTickets()
            throws Exception {

        Ticket ticket = sampleTicket();

        Pageable pageable = PageRequest.of(
                0,
                5,
                Sort.by(Sort.Direction.DESC, "id")
        );

        Page<Ticket> ticketPage = new PageImpl<>(
                List.of(ticket),
                pageable,
                1
        );

        when(ticketService.getAllTickets(
                eq(USER_ID),
                eq(ADMIN),
                any(Pageable.class)
        )).thenReturn(ticketPage);

        mockMvc.perform(get("/api/tickets")
                        .param("page", "0")
                        .param("size", "5")
                        .param("sortBy", "id")
                        .param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title")
                        .value("Login issue"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.number").value(0));

        verify(ticketService).getAllTickets(
                eq(USER_ID),
                eq(ADMIN),
                any(Pageable.class)
        );
    }

    @Test
    void getAllTickets_ShouldUseRequestedSorting()
            throws Exception {

        Ticket ticket = sampleTicket();

        Page<Ticket> ticketPage = new PageImpl<>(
                List.of(ticket),
                PageRequest.of(
                        1,
                        10,
                        Sort.by(Sort.Direction.ASC, "title")
                ),
                11
        );

        when(ticketService.getAllTickets(
                eq(USER_ID),
                eq(ADMIN),
                any(Pageable.class)
        )).thenReturn(ticketPage);

        mockMvc.perform(get("/api/tickets")
                        .param("page", "1")
                        .param("size", "10")
                        .param("sortBy", "title")
                        .param("direction", "asc"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor =
                ArgumentCaptor.forClass(Pageable.class);

        verify(ticketService).getAllTickets(
                eq(USER_ID),
                eq(ADMIN),
                captor.capture()
        );

        Pageable actualPageable = captor.getValue();

        assert actualPageable.getPageNumber() == 1;
        assert actualPageable.getPageSize() == 10;

        Sort.Order order =
                actualPageable.getSort().getOrderFor("title");

        assert order != null;
        assert order.isAscending();
    }

    // ==========================================
    // 3. PAGINATION VALIDATION TESTS
    // ==========================================

    @Test
    void getAllTickets_ShouldRejectNegativePage()
            throws Exception {

        mockMvc.perform(get("/api/tickets")
                        .param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Page number cannot be negative"));
    }

    @Test
    void getAllTickets_ShouldRejectZeroPageSize()
            throws Exception {

        mockMvc.perform(get("/api/tickets")
                        .param("size", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Page size must be between 1 and 100"));
    }

    @Test
    void getAllTickets_ShouldRejectPageSizeAbove100()
            throws Exception {

        mockMvc.perform(get("/api/tickets")
                        .param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Page size must be between 1 and 100"));
    }

    @Test
    void getAllTickets_ShouldRejectInvalidSortingField()
            throws Exception {

        mockMvc.perform(get("/api/tickets")
                        .param("sortBy", "password"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Invalid sorting field: password"));
    }

    @Test
    void getAllTickets_ShouldRejectInvalidSortingDirection()
            throws Exception {

        mockMvc.perform(get("/api/tickets")
                        .param("direction", "random"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Invalid sorting direction. Use asc or desc"));
    }

    // ==========================================
    // 4. SEARCH TEST
    // ==========================================

    @Test
    void searchTickets_ShouldReturnMatchingTickets()
            throws Exception {

        when(ticketService.searchTickets(
                "login",
                USER_ID,
                ADMIN
        )).thenReturn(List.of(sampleTicket()));

        mockMvc.perform(get("/api/tickets/search")
                        .param("title", "login"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title")
                        .value("Login issue"));

        verify(ticketService).searchTickets(
                "login",
                USER_ID,
                ADMIN
        );
    }

    // ==========================================
    // 5. INDIVIDUAL FILTER TESTS
    // ==========================================

    @Test
    void filterByStatus_ShouldReturnMatchingTickets()
            throws Exception {

        when(ticketService.filterByStatus(
                "OPEN",
                USER_ID,
                ADMIN
        )).thenReturn(List.of(sampleTicket()));

        mockMvc.perform(get("/api/tickets/filter/status")
                        .param("status", "OPEN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(ticketService).filterByStatus(
                "OPEN",
                USER_ID,
                ADMIN
        );
    }

    @Test
    void filterByPriority_ShouldReturnMatchingTickets()
            throws Exception {

        when(ticketService.filterByPriority(
                "HIGH",
                USER_ID,
                ADMIN
        )).thenReturn(List.of(sampleTicket()));

        mockMvc.perform(get("/api/tickets/filter/priority")
                        .param("priority", "HIGH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(ticketService).filterByPriority(
                "HIGH",
                USER_ID,
                ADMIN
        );
    }

    @Test
    void filterByCategory_ShouldReturnMatchingTickets()
            throws Exception {

        when(ticketService.filterByCategory(
                "TECHNICAL",
                USER_ID,
                ADMIN
        )).thenReturn(List.of(sampleTicket()));

        mockMvc.perform(get("/api/tickets/filter/category")
                        .param("category", "TECHNICAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(ticketService).filterByCategory(
                "TECHNICAL",
                USER_ID,
                ADMIN
        );
    }

    // ==========================================
    // 6. COMBINED FILTER TESTS
    // ==========================================

    @Test
    void filterTickets_ShouldReturnMatchingTickets()
            throws Exception {

        when(ticketService.filterTickets(
                "OPEN",
                "HIGH",
                "TECHNICAL",
                "login",
                USER_ID,
                ADMIN
        )).thenReturn(List.of(sampleTicket()));

        mockMvc.perform(get("/api/tickets/filter")
                        .param("status", "OPEN")
                        .param("priority", "HIGH")
                        .param("category", "TECHNICAL")
                        .param("title", "login"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(ticketService).filterTickets(
                "OPEN",
                "HIGH",
                "TECHNICAL",
                "login",
                USER_ID,
                ADMIN
        );
    }

    @Test
    void filterTickets_ShouldAllowEmptyFilters()
            throws Exception {

        when(ticketService.filterTickets(
                null,
                null,
                null,
                null,
                USER_ID,
                ADMIN
        )).thenReturn(List.of(sampleTicket()));

        mockMvc.perform(get("/api/tickets/filter"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(ticketService).filterTickets(
                null,
                null,
                null,
                null,
                USER_ID,
                ADMIN
        );
    }

    // ==========================================
    // 7. GET TICKET BY ID TESTS
    // ==========================================

    @Test
    void getTicketById_ShouldReturnTicket()
            throws Exception {

        when(ticketService.getTicketById(
                1L,
                USER_ID,
                ADMIN
        )).thenReturn(sampleTicket());

        mockMvc.perform(get("/api/tickets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Login issue"))
                .andExpect(jsonPath("$.status")
                        .value("OPEN"));

        verify(ticketService).getTicketById(
                1L,
                USER_ID,
                ADMIN
        );
    }

    @Test
    void getTicketById_ShouldReturnNotFound_WhenTicketDoesNotExist()
            throws Exception {

        when(ticketService.getTicketById(
                99L,
                USER_ID,
                ADMIN
        )).thenThrow(new ResourceNotFoundException(
                "Ticket not found with id: 99"
        ));

        mockMvc.perform(get("/api/tickets/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value("Ticket not found with id: 99"));
    }

    // ==========================================
    // 8. UPDATE TICKET TESTS
    // ==========================================

    @Test
    void updateTicket_ShouldReturnUpdatedTicket()
            throws Exception {

        Ticket updatedTicket = new Ticket(
                "Updated login issue",
                "Updated description",
                "OPEN",
                "CRITICAL",
                "BILLING"
        );

        when(ticketService.updateTicket(
                eq(1L),
                any(Ticket.class),
                eq(USER_ID),
                eq(ADMIN)
        )).thenReturn(updatedTicket);

        String requestJson = """
                {
                    "title": "Updated login issue",
                    "description": "Updated description",
                    "priority": "CRITICAL",
                    "category": "BILLING"
                }
                """;

        mockMvc.perform(put("/api/tickets/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Updated login issue"))
                .andExpect(jsonPath("$.priority")
                        .value("CRITICAL"))
                .andExpect(jsonPath("$.category")
                        .value("BILLING"));

        verify(ticketService).updateTicket(
                eq(1L),
                any(Ticket.class),
                eq(USER_ID),
                eq(ADMIN)
        );
    }

    @Test
    void updateTicket_ShouldReturnBadRequest_WhenPriorityIsInvalid()
            throws Exception {

        when(ticketService.updateTicket(
                eq(1L),
                any(Ticket.class),
                eq(USER_ID),
                eq(ADMIN)
        )).thenThrow(new IllegalArgumentException(
                "Invalid ticket priority: URGENT"
        ));

        String requestJson = """
                {
                    "title": "Updated issue",
                    "description": "Updated description",
                    "priority": "URGENT",
                    "category": "TECHNICAL"
                }
                """;

        mockMvc.perform(put("/api/tickets/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Invalid ticket priority: URGENT"));
    }

    // ==========================================
    // 9. UPDATE TICKET STATUS TESTS
    // ==========================================

    @Test
    void updateTicketStatus_ShouldReturnUpdatedStatus()
            throws Exception {

        Ticket updatedTicket = sampleTicket();
        updatedTicket.setStatus("RESOLVED");

        when(ticketService.updateTicketStatus(
                1L,
                "RESOLVED",
                USER_ID,
                ADMIN
        )).thenReturn(updatedTicket);

        String requestJson = """
                {
                    "status": "RESOLVED"
                }
                """;

        mockMvc.perform(patch("/api/tickets/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("RESOLVED"));

        verify(ticketService).updateTicketStatus(
                1L,
                "RESOLVED",
                USER_ID,
                ADMIN
        );
    }

    @Test
    void updateTicketStatus_ShouldReturnBadRequest_WhenStatusIsInvalid()
            throws Exception {

        when(ticketService.updateTicketStatus(
                1L,
                "PENDING",
                USER_ID,
                ADMIN
        )).thenThrow(new IllegalArgumentException(
                "Invalid ticket status: PENDING"
        ));

        String requestJson = """
                {
                    "status": "PENDING"
                }
                """;

        mockMvc.perform(patch("/api/tickets/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Invalid ticket status: PENDING"));
    }

    // ==========================================
    // 10. DELETE TICKET TESTS
    // ==========================================

    @Test
    void deleteTicket_ShouldReturnSuccessMessage()
            throws Exception {

        doNothing().when(ticketService).deleteTicket(
                1L,
                USER_ID,
                ADMIN
        );

        mockMvc.perform(delete("/api/tickets/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Ticket deleted successfully"
                ));

        verify(ticketService).deleteTicket(
                1L,
                USER_ID,
                ADMIN
        );
    }

    @Test
    void deleteTicket_ShouldReturnNotFound_WhenTicketDoesNotExist()
            throws Exception {

        doThrow(new ResourceNotFoundException(
                "Ticket not found with id: 99"
        )).when(ticketService).deleteTicket(
                99L,
                USER_ID,
                ADMIN
        );

        mockMvc.perform(delete("/api/tickets/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value("Ticket not found with id: 99"));
    }
}
