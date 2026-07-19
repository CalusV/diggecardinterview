package no.diggecard.support.application;

import no.diggecard.support.api.CreateTicketRequest;
import no.diggecard.support.domain.SupportTicket;
import no.diggecard.support.domain.SupportTicketRepository;
import no.diggecard.support.domain.TicketStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class SupportTicketService {
    private final SupportTicketRepository repository;
    private final Clock clock;

    @Autowired
    public SupportTicketService(SupportTicketRepository repository) {
        this(repository, Clock.systemUTC());
    }

    SupportTicketService(SupportTicketRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public List<SupportTicket> listTickets() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(SupportTicket::createdAt).reversed())
                .toList();
    }

    public SupportTicket createTicket(CreateTicketRequest request) {
        SupportTicket ticket = new SupportTicket(
                UUID.randomUUID(),
                request.title().trim(),
                request.description().trim(),
                request.customerName().trim(),
                clock.instant(),
                TicketStatus.NEW
        );
        return repository.save(ticket);
    }

    public SupportTicket updateStatus(UUID id, TicketStatus status) {
        SupportTicket existing = repository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
        return repository.save(new SupportTicket(
                existing.id(), existing.title(), existing.description(), existing.customerName(),
                existing.createdAt(), status
        ));
    }
}
