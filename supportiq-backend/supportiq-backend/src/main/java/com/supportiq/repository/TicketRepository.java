
package com.supportiq.repository;

import com.supportiq.entity.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // Search tickets by title (case-insensitive)
    List<Ticket> findByTitleContainingIgnoreCase(String title);

    // Filter tickets by status
    List<Ticket> findByStatus(String status);

    // Filter tickets by priority
    List<Ticket> findByPriority(String priority);

    // Filter tickets by category
    List<Ticket> findByCategory(String category);

    // Existing combined filtering
    @Query("""
        SELECT t FROM Ticket t
        WHERE (:status IS NULL OR t.status = :status)
        AND (:priority IS NULL OR t.priority = :priority)
        AND (:category IS NULL OR t.category = :category)
        AND LOWER(t.title) LIKE
            LOWER(CONCAT('%', COALESCE(:title, ''), '%'))
        """)
    List<Ticket> filterTickets(
            @Param("status") String status,
            @Param("priority") String priority,
            @Param("category") String category,
            @Param("title") String title
    );

    // Combined filtering with database-level pagination and multi-field search
    @Query(
            value = """
            SELECT t FROM Ticket t
            WHERE (:status IS NULL OR t.status = :status)
            AND (:priority IS NULL OR t.priority = :priority)
            AND (:category IS NULL OR t.category = :category)
            AND (
                LOWER(CAST(t.id AS string)) LIKE
                    LOWER(CONCAT('%', COALESCE(:title, ''), '%'))
                OR LOWER(t.title) LIKE
                    LOWER(CONCAT('%', COALESCE(:title, ''), '%'))
                OR LOWER(t.description) LIKE
                    LOWER(CONCAT('%', COALESCE(:title, ''), '%'))
                OR LOWER(t.category) LIKE
                    LOWER(CONCAT('%', COALESCE(:title, ''), '%'))
            )
            """,
            countQuery = """
            SELECT COUNT(t) FROM Ticket t
            WHERE (:status IS NULL OR t.status = :status)
            AND (:priority IS NULL OR t.priority = :priority)
            AND (:category IS NULL OR t.category = :category)
            AND (
                LOWER(CAST(t.id AS string)) LIKE
                    LOWER(CONCAT('%', COALESCE(:title, ''), '%'))
                OR LOWER(t.title) LIKE
                    LOWER(CONCAT('%', COALESCE(:title, ''), '%'))
                OR LOWER(t.description) LIKE
                    LOWER(CONCAT('%', COALESCE(:title, ''), '%'))
                OR LOWER(t.category) LIKE
                    LOWER(CONCAT('%', COALESCE(:title, ''), '%'))
            )
            """
    )
    Page<Ticket> filterTickets(
            @Param("status") String status,
            @Param("priority") String priority,
            @Param("category") String category,
            @Param("title") String title,
            Pageable pageable
    );

    @Query("""
    SELECT t FROM Ticket t
    WHERE t.createdBy.id = :userId
    AND (:status IS NULL OR t.status = :status)
    AND (:priority IS NULL OR t.priority = :priority)
    AND (:category IS NULL OR t.category = :category)
    AND LOWER(t.title) LIKE
        LOWER(CONCAT('%', COALESCE(:title, ''), '%'))
    """)
    List<Ticket> filterTicketsByOwner(
            @Param("userId") Long userId,
            @Param("status") String status,
            @Param("priority") String priority,
            @Param("category") String category,
            @Param("title") String title
    );

    @Query(
            value = """
        SELECT t FROM Ticket t
        WHERE t.createdBy.id = :userId
        AND (:status IS NULL OR t.status = :status)
        AND (:priority IS NULL OR t.priority = :priority)
        AND (:category IS NULL OR t.category = :category)
        AND (
            LOWER(CAST(t.id AS string)) LIKE
                LOWER(CONCAT('%', COALESCE(:title, ''), '%'))
            OR LOWER(t.title) LIKE
                LOWER(CONCAT('%', COALESCE(:title, ''), '%'))
            OR LOWER(t.description) LIKE
                LOWER(CONCAT('%', COALESCE(:title, ''), '%'))
            OR LOWER(t.category) LIKE
                LOWER(CONCAT('%', COALESCE(:title, ''), '%'))
        )
        """,
            countQuery = """
        SELECT COUNT(t) FROM Ticket t
        WHERE t.createdBy.id = :userId
        AND (:status IS NULL OR t.status = :status)
        AND (:priority IS NULL OR t.priority = :priority)
        AND (:category IS NULL OR t.category = :category)
        AND (
            LOWER(CAST(t.id AS string)) LIKE
                LOWER(CONCAT('%', COALESCE(:title, ''), '%'))
            OR LOWER(t.title) LIKE
                LOWER(CONCAT('%', COALESCE(:title, ''), '%'))
            OR LOWER(t.description) LIKE
                LOWER(CONCAT('%', COALESCE(:title, ''), '%'))
            OR LOWER(t.category) LIKE
                LOWER(CONCAT('%', COALESCE(:title, ''), '%'))
        )
        """
    )
    Page<Ticket> filterTicketsByOwner(
            @Param("userId") Long userId,
            @Param("status") String status,
            @Param("priority") String priority,
            @Param("category") String category,
            @Param("title") String title,
            Pageable pageable
    );

    // Find all tickets created by a specific customer
    List<Ticket> findByCreatedBy_Id(Long userId);

    // Find a specific ticket only if it belongs to that customer
    Optional<Ticket> findByIdAndCreatedBy_Id(Long ticketId, Long userId);

    // Customer-specific ticket retrieval
    Page<Ticket> findByCreatedBy_Id(Long userId, Pageable pageable);

    List<Ticket> findByCreatedBy_IdAndTitleContainingIgnoreCase(
            Long userId, String title);

    List<Ticket> findByCreatedBy_IdAndStatus(
            Long userId, String status);

    List<Ticket> findByCreatedBy_IdAndPriority(
            Long userId, String priority);

    List<Ticket> findByCreatedBy_IdAndCategory(
            Long userId, String category);
}
