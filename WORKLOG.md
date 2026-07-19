# Arbeidslogg

1. **AI-verktøy og kontekst**
   Jeg brukte Codex som AI-assistent for spesifikasjon, kodegenerering,
   kvalitetssikring og dokumentasjon. Assistenten fikk ticket-beskrivelsen,
   teknologivalgene Next.js og Java Spring Boot, samt føringer om lokal kjøring
   og et datalagringslag som senere kan byttes til PostgreSQL.

2. **Spesifikasjon før implementasjon**
   Før kode ble opprettet, brukte jeg AI til å strukturere behovet i formål,
   funksjonelle krav, akseptansekriterier, datamodell, API-kontrakt,
   validering, testkrav og avgrensninger. Jeg gjorde eksplisitte valg om at
   backend eier ID, tidspunkt og startstatus, og at API-et bruker stabile
   engelske enum-verdier med norske visningstekster i UI.

3. **Arkitekturvalg**
   Jeg valgte en enkel lagdelt backend: REST-controller, applikasjonstjeneste,
   domene og repository-grensesnitt. CSV er én repository-implementasjon. Det
   gjør at en senere PostgreSQL-implementasjon kan byttes inn uten endringer i
   controller eller forretningslogikk.

4. **AI-generert grunnstruktur**
   AI genererte grunnskjelettet for Spring Boot og Next.js, inkludert DTO-er,
   API-klient, CORS-konfigurasjon, validering, standardiserte feilresponser og
   brukergrensesnitt for opprettelse, oversikt og statusendring. Jeg brukte en
   eksplisitt API-kontrakt som felles referanse mellom frontend og backend.

5. **Kvalitetssikring og korrigeringer**
   Jeg kontrollerte at CSV-lagring ikke lekket inn i API- eller tjenestelaget,
   og at CSV-håndteringen støtter komma, anførselstegn og linjeskift. Under
   testing oppdaget jeg at samme CSV-format ble brukt for lesing og skriving,
   slik at headeren ikke ble skrevet. Dette ble rettet ved å skille lese- og
   skriveformatet.

6. **Oppstartsfeil og læring**
   Spring Boot klarte først ikke å velge korrekt konstruktør i
   `SupportTicketService` og senere i `CsvSupportTicketRepository`, fordi
   testvennlige ekstrakonstruktører gjorde avhengighetsvalget tvetydig. Jeg
   markerte produksjonskonstruktørene eksplisitt for dependency injection og la
   til en Spring-konteksttest, slik at tilsvarende feil fanges automatisk.

7. **Testing**
   Jeg verifiserte opprettelse med servergenerert metadata, CSV-persistens på
   tvers av repository-instanser, statusoppdatering og oppstart av hele
   Spring-konteksten. I tillegg ble den komplette flyten kontrollert manuelt:
   opprett henvendelse, endre status, restart backend/Compose-stack og bekreft
   at data fortsatt finnes.

8. **Lokal levering og Docker**
   Etter at den manuelle oppstarten fungerte, la jeg til Docker Compose med
   separate containere for frontend og backend. CSV-data monteres fra
   `./data` på vertsmaskinen. Oppsettet er bygget og testet lokalt med
   `docker compose up --build`, og gir en reproduserbar demonstrasjon på en
   annen maskin.

9. **Prioriteringer videre**
   Med mer tid ville jeg implementert PostgreSQL bak repository-grensesnittet,
   lagt til REST-integrasjonstester og e2e-tester, samt innlogging,
   autorisasjon, bedre observability og CI. To moderate transitive
   PostCSS-funn fra `npm audit` er dokumentert; audit-verktøyet tilbyr ikke en
   trygg automatisk oppgradering, så jeg har bevisst ikke brukt
   `npm audit fix --force`.
