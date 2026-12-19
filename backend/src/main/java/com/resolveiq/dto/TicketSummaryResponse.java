package com.resolveiq.dto;

import com.resolveiq.entity.Ticket;
import com.resolveiq.entity.TicketCategory;
import com.resolveiq.entity.TicketPriority;
import com.resolveiq.entity.TicketStatus;

import java.time.Instant;

public record TicketSummaryResponse(
        Long id,
        String ticketNumber,
        String subject,
        TicketCategory category,
        TicketPriority priority,
        TicketStatus status,
        String createdByName,
        String assignedToName,
        Instant createdAt,
        Instant updatedAt
) {
    public static TicketSummaryResponse from(Ticket ticket) {
        return new TicketSummaryResponse(
                ticket.getId(),
                ticket.getTicketNumber(),
                ticket.getSubject(),
                ticket.getCategory(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getCreatedBy().getFullName(),
                ticket.getAssignedTo() == null ? null : ticket.getAssignedTo().getFullName(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt()
        );
    }
}
