package no.diggecard.support.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Lagringsgrense for domenet. CSV og PostgreSQL skal implementere denne,
 * uten at API- eller applikasjonslaget må endres.
 */
public interface SupportTicketRepository {
    List<SupportTicket> findAll();

    Optional<SupportTicket> findById(UUID id);

    SupportTicket save(SupportTicket ticket);
}
