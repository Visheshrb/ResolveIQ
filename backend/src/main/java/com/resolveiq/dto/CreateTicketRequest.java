package com.resolveiq.dto;

import com.resolveiq.entity.TicketCategory;
import com.resolveiq.entity.TicketPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
        @NotBlank @Size(max = 220) String subject,
        @NotBlank String description,
        @NotNull TicketCategory category,
        @NotNull TicketPriority priority
) {
}
