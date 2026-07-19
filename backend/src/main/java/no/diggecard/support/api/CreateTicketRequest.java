package no.diggecard.support.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
        @NotBlank(message = "Tittel er påkrevd")
        @Size(max = 120, message = "Tittel kan ikke være lengre enn 120 tegn")
        String title,

        @NotBlank(message = "Beskrivelse er påkrevd")
        @Size(max = 2000, message = "Beskrivelse kan ikke være lengre enn 2000 tegn")
        String description,

        @NotBlank(message = "Kundenavn er påkrevd")
        @Size(max = 120, message = "Kundenavn kan ikke være lengre enn 120 tegn")
        String customerName
) { }
