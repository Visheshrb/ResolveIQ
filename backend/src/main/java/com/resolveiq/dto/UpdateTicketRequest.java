package com.resolveiq.dto;

import com.resolveiq.entity.TicketCategory;
import com.resolveiq.entity.TicketPriority;
import com.resolveiq.entity.TicketStatus;

public record UpdateTicketRequest(
        TicketStatus status,
        TicketPriority priority,
        TicketCategory category,
        Long assignedToId
) {
}
