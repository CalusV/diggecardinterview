package no.diggecard.support.api;

import no.diggecard.support.domain.SupportTicket;
import no.diggecard.support.domain.TicketStatus;

import java.time.Instant;
import java.util.UUID;

public record TicketResponse(
        UUID id,
        String title,
        String description,
        String customerName,
        Instant createdAt,
        TicketStatus status
) {
    public static TicketResponse from(SupportTicket ticket) {
        return new TicketResponse(
                ticket.id(), ticket.title(), ticket.description(), ticket.customerName(),
                ticket.createdAt(), ticket.status());
    }
}
