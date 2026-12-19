package com.resolveiq.dto;

import com.resolveiq.entity.Ticket;
import com.resolveiq.entity.TicketCategory;
import com.resolveiq.entity.TicketPriority;
import com.resolveiq.entity.TicketStatus;

import java.time.Instant;
import java.util.List;

public record TicketDetailResponse(
        Long id,
        String ticketNumber,
        String subject,
        String description,
        TicketCategory category,
        TicketPriority priority,
        TicketStatus status,
        UserResponse createdBy,
        UserResponse assignedTo,
        String aiSummary,
        Instant createdAt,
        Instant updatedAt,
        Instant resolvedAt,
        List<CommentResponse> comments,
        List<HistoryResponse> history
) {
    public static TicketDetailResponse from(
            Ticket ticket,
            List<CommentResponse> comments,
            List<HistoryResponse> history
    ) {
        return new TicketDetailResponse(
                ticket.getId(),
                ticket.getTicketNumber(),
                ticket.getSubject(),
                ticket.getDescription(),
                ticket.getCategory(),
                ticket.getPriority(),
                ticket.getStatus(),
                UserResponse.from(ticket.getCreatedBy()),
                ticket.getAssignedTo() == null ? null : UserResponse.from(ticket.getAssignedTo()),
                ticket.getAiSummary(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt(),
                ticket.getResolvedAt(),
                comments,
                history
        );
    }
}
