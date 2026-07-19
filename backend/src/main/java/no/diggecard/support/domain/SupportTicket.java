package no.diggecard.support.domain;

import java.time.Instant;
import java.util.UUID;

public record SupportTicket(
        UUID id,
        String title,
        String description,
        String customerName,
        Instant createdAt,
        TicketStatus status
) { }
