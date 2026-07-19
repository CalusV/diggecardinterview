package no.diggecard.support.infrastructure;

import no.diggecard.support.domain.SupportTicket;
import no.diggecard.support.domain.TicketStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CsvSupportTicketRepositoryTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void persistsAndReadsTicketAcrossRepositoryInstances() {
        Path csvPath = temporaryDirectory.resolve("data/support-tickets.csv");
        SupportTicket ticket = new SupportTicket(
                UUID.randomUUID(),
                "Kortet, fungerer ikke",
                "Betaling blir avvist.\nKunden prøvde igjen.",
                "Ola \"Olsen\"",
                Instant.parse("2026-07-19T10:30:00Z"),
                TicketStatus.NEW
        );

        new CsvSupportTicketRepository(csvPath).save(ticket);

        assertThat(new CsvSupportTicketRepository(csvPath).findAll()).containsExactly(ticket);
    }

    @Test
    void replacesExistingTicketWhenStatusChanges() {
        Path csvPath = temporaryDirectory.resolve("support-tickets.csv");
        var repository = new CsvSupportTicketRepository(csvPath);
        SupportTicket original = new SupportTicket(
                UUID.randomUUID(), "Kortet fungerer ikke", "Avvist", "Ola Nordmann",
                Instant.parse("2026-07-19T10:30:00Z"), TicketStatus.NEW);

        repository.save(original);
        repository.save(new SupportTicket(
                original.id(), original.title(), original.description(), original.customerName(),
                original.createdAt(), TicketStatus.RESOLVED));

        assertThat(repository.findAll()).containsExactly(new SupportTicket(
                original.id(), original.title(), original.description(), original.customerName(),
                original.createdAt(), TicketStatus.RESOLVED));
    }
}
