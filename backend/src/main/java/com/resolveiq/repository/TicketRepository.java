package com.resolveiq.repository;

import com.resolveiq.entity.Ticket;
import com.resolveiq.entity.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByIdAndOrganizationId(Long id, Long organizationId);

    @Query("""
            SELECT t FROM Ticket t
            WHERE t.organization.id = :orgId
              AND (:status IS NULL OR t.status = :status)
              AND (:priority IS NULL OR t.priority = :priority)
              AND (:category IS NULL OR t.category = :category)
              AND (:assigneeId IS NULL OR t.assignedTo.id = :assigneeId)
              AND (:createdById IS NULL OR t.createdBy.id = :createdById)
              AND (
                    :q IS NULL OR :q = ''
                    OR LOWER(t.subject) LIKE LOWER(CONCAT('%', :q, '%'))
                    OR LOWER(t.ticketNumber) LIKE LOWER(CONCAT('%', :q, '%'))
                    OR LOWER(t.description) LIKE LOWER(CONCAT('%', :q, '%'))
                  )
            """)
    Page<Ticket> search(
            @Param("orgId") Long orgId,
            @Param("status") com.resolveiq.entity.TicketStatus status,
            @Param("priority") com.resolveiq.entity.TicketPriority priority,
            @Param("category") com.resolveiq.entity.TicketCategory category,
            @Param("assigneeId") Long assigneeId,
            @Param("createdById") Long createdById,
            @Param("q") String q,
            Pageable pageable
    );

    long countByOrganizationId(Long organizationId);
    long countByOrganizationIdAndStatus(Long organizationId, TicketStatus status);
    long countByOrganizationIdAndStatusAndResolvedAtAfter(Long organizationId, TicketStatus status, Instant after);
    long countByOrganizationIdAndPriorityAndStatusIn(Long organizationId, com.resolveiq.entity.TicketPriority priority, List<TicketStatus> statuses);

    List<Ticket> findTop8ByOrganizationIdOrderByCreatedAtDesc(Long organizationId);
    List<Ticket> findByOrganizationIdAndStatusInOrderByUpdatedAtAsc(Long organizationId, List<TicketStatus> statuses);
    List<Ticket> findByOrganizationIdAndStatusIn(Long organizationId, List<TicketStatus> statuses);
    List<Ticket> findByOrganizationIdAndAssignedToIdAndStatusIn(Long organizationId, Long assignedToId, List<TicketStatus> statuses);
}
