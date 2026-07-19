# Spesifikasjon: administrasjon av supporthenvendelser

## 1. Formål

Løsningen skal gi en enkel, lokal webapplikasjon for å registrere og følge opp
supporthenvendelser. En bruker skal kunne opprette en henvendelse, se alle
registrerte henvendelser og endre status på en henvendelse.

Formålet med caset er å demonstrere en spec-driven utviklingsprosess: Denne
spesifikasjonen skal være grunnlag for AI-assistert implementasjon, testing og
kvalitetssikring. Løsningen skal være enkel nok til å fullføres innen
tidsrammen, men ha en struktur som gjør at CSV-lagring kan erstattes med for
eksempel PostgreSQL uten å endre API eller forretningsregler.

## 2. Omfang

### I omfang

- Opprette supporthenvendelser.
- Vise en liste over alle supporthenvendelser.
- Endre status på en eksisterende henvendelse.
- Vedvarende lokal lagring i CSV.
- Et nettbasert brukergrensesnitt i Next.js.
- Et REST-API i Java Spring Boot.
- Minst én automatisert test.
- Dokumentert lokal oppstart.

### Utenfor omfang

- Innlogging, roller og tilgangsstyring.
- Redigering eller sletting av henvendelser.
- Søk, filtrering, sortering og paginering.
- Varslinger, e-post, vedlegg eller kommentarer.
- Produksjonssetting, skytjenester og avansert overvåking.
- Optimalisering for stor trafikk eller mange samtidige skriv.

## 3. Funksjonelle krav

### FR-1: Opprette henvendelse

Brukeren skal kunne opprette en supporthenvendelse fra brukergrensesnittet med
feltene `tittel`, `beskrivelse` og `kundenavn`.

Backend skal generere `id` og `opprettetTidspunkt`, og alltid sette
startstatus til `Ny`. Klienten skal ikke kunne overstyre disse verdiene ved
opprettelse.

### FR-2: Vise henvendelser

Brukeren skal kunne se en liste med alle registrerte supporthenvendelser.
Hver rad eller kortvisning skal vise tittel, kundenavn, beskrivelse,
opprettet tidspunkt og gjeldende status.

### FR-3: Endre status

Brukeren skal kunne velge og lagre én av følgende statuser for hver
henvendelse:

- `Ny`
- `Under behandling`
- `Løst`

Når oppdateringen lykkes, skal brukergrensesnittet vise den nye statusen uten
at brukeren må laste nettlesersiden på nytt.

### FR-4: Vedvarende lagring

Opprettede og oppdaterte henvendelser skal lagres i en CSV-fil. Dataene skal
kunne leses etter at backend har blitt startet på nytt.

## 4. Akseptansekriterier

| ID | Kriterium |
| --- | --- |
| AC-1 | Når brukeren sender inn et skjema med gyldig tittel, beskrivelse og kundenavn, opprettes henvendelsen og vises i listen. |
| AC-2 | En ny henvendelse har en unik ID, et tidspunkt satt av backend og statusen `Ny`. |
| AC-3 | Listen viser tittel, beskrivelse, kundenavn, opprettet tidspunkt og status for alle lagrede henvendelser. |
| AC-4 | Når brukeren endrer status til en tillatt verdi, lagres og vises den nye statusen. |
| AC-5 | En ukjent henvendelses-ID ved statusendring gir en tydelig feil og endrer ingen data. |
| AC-6 | Forsøk på å opprette med manglende eller ugyldige felt gir valideringsfeil og lagrer ingen data. |
| AC-7 | Forsøk på å sette en ugyldig status gir valideringsfeil og beholder tidligere status. |
| AC-8 | Etter omstart av backend vises henvendelser som tidligere er lagret i CSV-filen. |
| AC-9 | Minst én automatisert test kjører grønt og kontrollerer en sentral forretningsregel. |

## 5. Datamodell

### SupportTicket

| Felt | Type | Opphav | Regler |
| --- | --- | --- | --- |
| `id` | UUID | Backend | Unik, ikke endringsbar. |
| `title` | String | Bruker | Påkrevd, trimmet, 1–120 tegn. |
| `description` | String | Bruker | Påkrevd, trimmet, 1–2 000 tegn. |
| `customerName` | String | Bruker | Påkrevd, trimmet, 1–120 tegn. |
| `createdAt` | Instant | Backend | Settes ved opprettelse, UTC, ikke endringsbar. |
| `status` | TicketStatus | Backend / statusoppdatering | Må være én av de tillatte verdiene. |

### TicketStatus

Følgende interne enum-verdier brukes i API og lagring:

| Enum-verdi | Visningstekst |
| --- | --- |
| `NEW` | Ny |
| `IN_PROGRESS` | Under behandling |
| `RESOLVED` | Løst |

Interne, språk-uavhengige enum-verdier gjør API og fremtidige integrasjoner
mer stabile. Brukergrensesnittet viser de norske tekstene.

### CSV-format

CSV-filen skal ha overskrift og følgende kolonner i denne rekkefølgen:

```csv
id,title,description,customerName,createdAt,status
```

CSV-lesing og -skriving skal håndtere komma, doble anførselstegn og linjeskift
i tekstfelt korrekt. Implementasjonen skal derfor bruke et CSV-bibliotek eller
tilsvarende korrekt escaping, ikke enkel splitting på komma.

## 6. Teknisk løsning og applikasjonsstruktur

### Teknologistack

- Frontend: Next.js med TypeScript.
- Backend: Java 21 og Spring Boot 3.
- API: REST over JSON.
- Validering: Jakarta Bean Validation i backend.
- Lagring: CSV i første versjon.

### Ansvarsdeling

```text
Next.js-brukergrensesnitt
        |
        | HTTP/JSON
        v
Spring REST-controller
        |
        v
Applikasjonstjeneste (use cases og forretningsregler)
        |
        v
SupportTicketRepository (grensesnitt)
        |
        +-- CsvSupportTicketRepository (nå)
        +-- PostgresSupportTicketRepository (senere)
```

- Frontend har ansvar for skjema, visning, lokale laste-/feiltilstander og kall
  til API-et.
- Controller har ansvar for HTTP-kontrakt, inn-/utgående DTO-er og riktig
  statuskode.
- Applikasjonstjenesten har ansvar for opprettelse, generering av ID/tidspunkt
  og statusoppdatering.
- Repository-grensesnittet skjuler datalagring for resten av applikasjonen.
- CSV-implementasjonen er eneste komponent som kjenner filformat og filsti.

### Foreslått katalogstruktur

```text
backend/
  src/main/java/.../
    api/                  # Controller, request- og response-DTO-er
    application/          # SupportTicketService
    domain/               # SupportTicket, TicketStatus, repository-grensesnitt
    infrastructure/csv/   # CSV-repository
  src/test/java/.../
frontend/
  app/                    # Side og UI-komponenter
  lib/api.ts              # API-klient og typer
data/
  support-tickets.csv
README.md
SPEC.md
WORKLOG.md
```

### API-kontrakt

| Metode | Endepunkt | Formål | Suksess |
| --- | --- | --- | --- |
| `GET` | `/api/tickets` | Hent alle henvendelser | `200 OK` |
| `POST` | `/api/tickets` | Opprett en henvendelse | `201 Created` |
| `PATCH` | `/api/tickets/{id}/status` | Oppdater status | `200 OK` |

`POST /api/tickets`:

```json
{
  "title": "Kortet fungerer ikke",
  "description": "Betalingen blir avvist i appen.",
  "customerName": "Ola Nordmann"
}
```

`PATCH /api/tickets/{id}/status`:

```json
{
  "status": "IN_PROGRESS"
}
```

Eksempel på respons fra opprettelse og statusoppdatering:

```json
{
  "id": "5e112c8e-fcc8-4a43-bd2b-1065bb2e65a3",
  "title": "Kortet fungerer ikke",
  "description": "Betalingen blir avvist i appen.",
  "customerName": "Ola Nordmann",
  "createdAt": "2026-07-19T10:30:00Z",
  "status": "IN_PROGRESS"
}
```

Listen returneres som en JSON-array. Rekkefølgen skal være nyeste opprettede
henvendelse først; dette er et eksplisitt, enkelt visningsvalg.

## 7. Validering og feilhåndtering

### Validering

- Tekstfelter trimmes før validering og lagring.
- Tomme eller manglende tekstfelter avvises.
- Lengdegrensene i datamodellen håndheves av backend.
- Status må være nøyaktig én gyldig enum-verdi.
- `id` i statusendepunktet må være en gyldig UUID.

Frontend skal gjengi feil som mottas fra backend. Backend er autoritativ for
validering, slik at reglene gjelder uavhengig av klient.

### Feilrespons

API-et skal returnere et konsistent JSON-format ved feil:

```json
{
  "status": 400,
  "error": "VALIDATION_ERROR",
  "message": "Tittel må være mellom 1 og 120 tegn.",
  "field": "title"
}
```

| Situasjon | HTTP-status | Feilkode |
| --- | --- | --- |
| Ugyldig/manglende input eller status | `400 Bad Request` | `VALIDATION_ERROR` |
| Ugyldig UUID-format | `400 Bad Request` | `VALIDATION_ERROR` |
| Henvendelse finnes ikke | `404 Not Found` | `TICKET_NOT_FOUND` |
| Uventet CSV-lese-/skrivefeil | `500 Internal Server Error` | `STORAGE_ERROR` |

Interne unntaksdetaljer og filsystemstier skal logges på backend, men ikke
eksponeres til brukeren.

## 8. Testkrav

Minstekravet er én automatisert test. Den anbefalte testen er en enhetstest av
applikasjonstjenesten som verifiserer at opprettelse:

- lagrer en henvendelse via repositoryet,
- tildeler ID og opprettet tidspunkt,
- setter status til `NEW` uavhengig av klientinput.

Hvis tiden tillater det, prioriteres videre tester i denne rekkefølgen:

1. Statusoppdatering lagrer tillatt status.
2. Statusoppdatering av ukjent ID gir ikke-funnet-feil.
3. Controller-test som verifiserer `400` ved manglende felt.
4. Integrasjonstest av CSV-repository med en midlertidig CSV-fil.

Før demonstrasjon skal det også gjennomføres en manuell smoke-test: opprett,
verifiser liste, endre status, start backend på nytt og verifiser data.

## 9. Avgrensninger og antakelser

- Løsningen brukes lokalt av én bruker eller med lav samtidighet.
- CSV-filen er ment for demo og liten datamengde; den har ikke transaksjoner,
  robust samtidighetskontroll eller skaleringsgarantier.
- Ved oppstart opprettes CSV-filen med overskrift dersom den ikke finnes.
- Korrupte CSV-data behandles som en lagringsfeil og skal ikke overskrives
  automatisk.
- Alle tidspunkt lagres som UTC i ISO-8601-format. UI kan vise dem i brukerens
  lokale tidssone.
- Det er ingen krav om statusflyt; alle tre statuser kan velges fra alle andre
  statuser.
- API-et er ikke autentisert og må ikke eksponeres offentlig.
- CSS og visuelt design holdes bevisst enkelt for å prioritere funksjonalitet,
  sporbar arkitektur og kvalitet.

## 10. Lokal kjøring og portabilitet

Applikasjonen skal kunne starte på en annen PC med dokumenterte forutsetninger.
README skal minst inneholde:

- nødvendig programvare og versjoner (Java 21, Node.js LTS og npm),
- kommando for å starte backend,
- kommando for å starte frontend,
- hvilke lokale adresser som brukes (for eksempel frontend på port 3000 og API
  på port 8080),
- hvor CSV-data lagres og hvordan den kan nullstilles for en ny demo.

En `docker-compose.yml` kan leveres som en praktisk, valgfri oppstartsmetode,
men er ikke nødvendig dersom den øker risiko eller tidsbruk. Uansett metode
skal CSV-data ligge utenfor byggartefakter slik at de består ved restart.
