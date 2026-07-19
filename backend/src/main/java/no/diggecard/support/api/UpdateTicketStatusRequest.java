package no.diggecard.support.api;

import jakarta.validation.constraints.NotNull;
import no.diggecard.support.domain.TicketStatus;

public record UpdateTicketStatusRequest(
        @NotNull(message = "Status er påkrevd") TicketStatus status
) { }
