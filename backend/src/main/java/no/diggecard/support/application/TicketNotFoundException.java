package no.diggecard.support.application;

import java.util.UUID;

public class TicketNotFoundException extends RuntimeException {
    public TicketNotFoundException(UUID id) {
        super("Supporthenvendelse " + id + " finnes ikke");
    }
}
