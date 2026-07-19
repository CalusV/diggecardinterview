package no.diggecard.support.infrastructure;

import no.diggecard.support.domain.SupportTicket;
import no.diggecard.support.domain.SupportTicketRepository;
import no.diggecard.support.domain.TicketStatus;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Filbasert repository for lokal bruk. Alle operasjoner synkroniseres for å
 * hindre at én applikasjonsinstans overskriver sine egne endringer.
 */
@Repository
public class CsvSupportTicketRepository implements SupportTicketRepository {
    private static final String[] HEADERS = {
            "id", "title", "description", "customerName", "createdAt", "status"
    };
    private static final CSVFormat READ_FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader()
            .setSkipHeaderRecord(true)
            .get();
    private static final CSVFormat WRITE_FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader(HEADERS)
            .get();

    private final Path csvPath;

    @Autowired
    public CsvSupportTicketRepository(@Value("${app.storage.csv-path}") String csvPath) {
        this(Path.of(csvPath));
    }

    CsvSupportTicketRepository(Path csvPath) {
        this.csvPath = csvPath.toAbsolutePath().normalize();
        ensureFileExists();
    }

    @Override
    public synchronized List<SupportTicket> findAll() {
        try (Reader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8);
             CSVParser parser = READ_FORMAT.parse(reader)) {
            List<SupportTicket> tickets = new ArrayList<>();
            for (CSVRecord record : parser) {
                tickets.add(toTicket(record));
            }
            return tickets;
        } catch (IOException | IllegalArgumentException exception) {
            throw new TicketStorageException("Kunne ikke lese supporthenvendelser", exception);
        }
    }

    @Override
    public synchronized Optional<SupportTicket> findById(UUID id) {
        return findAll().stream().filter(ticket -> ticket.id().equals(id)).findFirst();
    }

    @Override
    public synchronized SupportTicket save(SupportTicket ticket) {
        List<SupportTicket> tickets = new ArrayList<>(findAll());
        int existingIndex = indexOf(tickets, ticket.id());
        if (existingIndex >= 0) {
            tickets.set(existingIndex, ticket);
        } else {
            tickets.add(ticket);
        }
        writeAll(tickets);
        return ticket;
    }

    private SupportTicket toTicket(CSVRecord record) {
        return new SupportTicket(
                UUID.fromString(record.get("id")),
                record.get("title"),
                record.get("description"),
                record.get("customerName"),
                Instant.parse(record.get("createdAt")),
                TicketStatus.valueOf(record.get("status"))
        );
    }

    private int indexOf(List<SupportTicket> tickets, UUID id) {
        for (int index = 0; index < tickets.size(); index++) {
            if (tickets.get(index).id().equals(id)) {
                return index;
            }
        }
        return -1;
    }

    private void ensureFileExists() {
        if (Files.exists(csvPath)) {
            return;
        }
        writeAll(List.of());
    }

    private void writeAll(List<SupportTicket> tickets) {
        Path parent = csvPath.getParent();
        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path temporaryFile = Files.createTempFile(parent, "support-tickets-", ".csv");
            try {
                try (Writer writer = Files.newBufferedWriter(temporaryFile, StandardCharsets.UTF_8);
                     CSVPrinter printer = new CSVPrinter(writer, WRITE_FORMAT)) {
                    for (SupportTicket ticket : tickets) {
                        printer.printRecord(
                                ticket.id(), ticket.title(), ticket.description(), ticket.customerName(),
                                ticket.createdAt(), ticket.status());
                    }
                }
                moveIntoPlace(temporaryFile);
            } finally {
                Files.deleteIfExists(temporaryFile);
            }
        } catch (IOException exception) {
            throw new TicketStorageException("Kunne ikke lagre supporthenvendelser", exception);
        }
    }

    private void moveIntoPlace(Path temporaryFile) throws IOException {
        try {
            Files.move(temporaryFile, csvPath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(temporaryFile, csvPath, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
