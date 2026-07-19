package no.diggecard.support.application;

import no.diggecard.support.api.CreateTicketRequest;
import no.diggecard.support.domain.SupportTicket;
import no.diggecard.support.domain.SupportTicketRepository;
import no.diggecard.support.domain.TicketStatus;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class SupportTicketServiceTest {
    @Test
    void createsTicketWithServerGeneratedMetadataAndNewStatus() {
        var repository = new FakeRepository();
        var clock = Clock.fixed(Instant.parse("2026-07-19T10:30:00Z"), ZoneOffset.UTC);
        var service = new SupportTicketService(repository, clock);

        SupportTicket ticket = service.createTicket(new CreateTicketRequest(
                "  Kortet fungerer ikke  ", "  Betaling blir avvist.  ", "  Ola Nordmann  "));

        assertThat(ticket.id()).isNotNull();
        assertThat(ticket.createdAt()).isEqualTo(Instant.parse("2026-07-19T10:30:00Z"));
        assertThat(ticket.status()).isEqualTo(TicketStatus.NEW);
        assertThat(ticket.title()).isEqualTo("Kortet fungerer ikke");
        assertThat(ticket.description()).isEqualTo("Betaling blir avvist.");
        assertThat(ticket.customerName()).isEqualTo("Ola Nordmann");
        assertThat(repository.savedTickets()).containsExactly(ticket);
    }

    private static final class FakeRepository implements SupportTicketRepository {
        private final List<SupportTicket> savedTickets = new ArrayList<>();

        @Override
        public List<SupportTicket> findAll() {
            return List.copyOf(savedTickets);
        }

        @Override
        public Optional<SupportTicket> findById(UUID id) {
            return savedTickets.stream().filter(ticket -> ticket.id().equals(id)).findFirst();
        }

        @Override
        public SupportTicket save(SupportTicket ticket) {
            savedTickets.removeIf(existing -> existing.id().equals(ticket.id()));
            savedTickets.add(ticket);
            return ticket;
        }

        List<SupportTicket> savedTickets() {
            return List.copyOf(savedTickets);
        }
    }
}
