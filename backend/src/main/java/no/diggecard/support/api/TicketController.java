package no.diggecard.support.api;

import jakarta.validation.Valid;
import no.diggecard.support.application.SupportTicketService;
import no.diggecard.support.domain.SupportTicket;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    private final SupportTicketService service;

    public TicketController(SupportTicketService service) {
        this.service = service;
    }

    @GetMapping
    public List<TicketResponse> listTickets() {
        return service.listTickets().stream().map(TicketResponse::from).toList();
    }

    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(@Valid @RequestBody CreateTicketRequest request) {
        SupportTicket ticket = service.createTicket(request);
        return ResponseEntity
                .created(URI.create("/api/tickets/" + ticket.id()))
                .body(TicketResponse.from(ticket));
    }

    @PatchMapping("/{id}/status")
    public TicketResponse updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTicketStatusRequest request
    ) {
        return TicketResponse.from(service.updateStatus(id, request.status()));
    }
}
