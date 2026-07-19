# Arbeidslogg

**Tidsbruk:** 19. juli, kl. 19:18–20:41 (ca. 83 minutter, innenfor
to-timersrammen).

**AI-verktøy:** OpenAI Codex desktop, med GPT-5. Jeg skrev ikke kode manuelt;
Codex genererte kode og dokumentasjon på grunnlag av mine instruksjoner.
Min rolle var å gi kontekst, ta arkitektur- og prioriteringsvalg, utfordre
antakelser, verifisere resultatet og godkjenne eller korrigere neste steg.

1. **19:18 – Oppstart og avgrensning**
   Startet caset i Codex med ticket-beskrivelsen. Jeg avgrenset løsningen til
   Next.js, Java Spring Boot, lokal kjøring og en lagringsabstraksjon som kan
   bytte fra CSV til PostgreSQL senere.

2. **19:25 – AI-generert spesifikasjon**
   Ba Codex strukturere behovet i formål, funksjonelle krav,
   akseptansekriterier, datamodell, API-kontrakt, validering, testkrav og
   avgrensninger. Jeg besluttet at backend eier ID, tidspunkt og startstatus,
   og at API-et bruker stabile engelske enum-verdier med norske tekster i UI.

3. **19:29–19:41 – Skjelett, kontrakt og første manuelle kontroll**
   Codex genererte frontend-/backend-skjelett, REST-kontrakt, validering,
   feilformat og grunnleggende UI. Codex sitt isolerte miljø fikk ikke kjørt
   npm, så jeg verifiserte dette i min vanlige PowerShell og bekreftet at npm
   fungerte. Deretter testet jeg frontend manuelt: opprettelse og
   statusendring fungerte.

4. **19:44 – Avhengigheter og sikkerhet**
   `npm audit` viste kritiske funn. Jeg ba Codex oppgradere eksplisitt til
   kompatible Next.js- og ESLint-versjoner, fremfor å bruke en ukontrollert
   `npm audit fix --force`. To moderate transitive PostCSS-funn gjenstår;
   audit-verktøyet tilbød ingen trygg oppgradering, og jeg prioriterte derfor
   dokumentasjon fremfor en risikabel versjonsendring i et demoprosjekt.

5. **19:48–19:55 – Persistens, feilretting og tester**
   Jeg prioriterte CSV-persistens fordi in-memory-lagring ikke oppfylte caset.
   Codex erstattet repository-implementasjonen med CSV, med korrekt håndtering
   av komma, anførselstegn og linjeskift. Testene avdekket en CSV-header-feil,
   som ble rettet. To Spring dependency-injection-feil ble også avdekket ved
   oppstart; Codex korrigerte dem, og jeg ba om en Spring-konteksttest for å
   fange samme klasse feil automatisk.

6. **20:03 – Reproduserbar lokal levering**
   Jeg besluttet å bruke Docker Compose, etter å ha vurdert at det ville gjøre
   demonstrasjonen mer forutsigbar på en annen maskin. Codex opprettet separate
   Dockerfiler for frontend og backend, med CSV-data montert utenfor
   containerne slik at data beholdes ved restart.

7. **20:03–20:32 – Docker, UI og ende-til-ende-kontroll**
   Codex bygget og testet Compose-stacken. Jeg stoppet manuelt kjørende
   tjenester da de opptok standardportene, og verifiserte deretter at
   containerne startet og svarte på port 3000 og 8080. Jeg ba også om en
   visuell forbedring av UI-et: mer strukturert skjema, responsiv tabell,
   statusbrikker og tydeligere saksoversikt.

8. **20:32 – Dokumentasjon og kildekode**
   Codex laget README, API-kontrakt, spesifikasjon og denne arbeidsloggen. Jeg
   kvalitetssikret at README har Docker som anbefalt oppstart og manuell
   Java/Node-oppstart som reserve. Jeg opprettet en initial Git-commit og
   publiserte prosjektet til GitHub.

9. **20:38–20:41 – Test på demo-PC og avslutning**
   På demo-PCen hentet jeg prosjektet og kjørte `docker compose up --build`.
   Jeg verifiserte frontend på `localhost:3000`, opprettelse av henvendelse,
   statusendring og at CSV-data beholdes etter restart. Løsningen vurderes som
   klar for intervjuet.

## Bevisste avgrensninger og neste steg

Løsningen er for lokal demo og én instans. Med mer tid ville jeg lagt til en
PostgreSQL-implementasjon bak samme repository-grensesnitt,
REST-integrasjonstester, e2e-tester, autentisering/autorisasjon,
observability og CI.
