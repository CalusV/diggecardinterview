# Diggecard – supporthenvendelser

En lokal webapplikasjon for å opprette, vise og følge opp
supporthenvendelser. Løsningen består av et Next.js-brukergrensesnitt og et
Java Spring Boot-API, med CSV som vedvarende lagring.

## Funksjonalitet

- Opprett en supporthenvendelse med tittel, beskrivelse og kundenavn.
- Se alle registrerte henvendelser.
- Endre status til **Ny**, **Under behandling** eller **Løst**.
- Behold data og statusendringer etter restart.

## Arkitektur

```text
Nettleser
   |
   v
Next.js frontend :3000  ──HTTP/JSON──>  Spring Boot API :8080
                                             |
                                             v
                                   SupportTicketRepository
                                             |
                                             v
                              CSV-fil: data/support-tickets.csv
```

Backend bruker et repository-grensesnitt mellom forretningslogikk og
datalagring. CSV-implementasjonen kan derfor erstattes av for eksempel en
PostgreSQL-implementasjon uten endringer i API-controlleren eller
applikasjonstjenesten.

## Anbefalt oppstart: Docker Compose

### Forutsetninger

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) er
  installert og startet.
- Prosjektmappen er kopiert til maskinen som skal brukes.
- Internett kreves første gang, slik at Docker kan hente baseimages og bygge
  avhengigheter.

### Start applikasjonen

Kjør fra prosjektroten:

```powershell
docker compose up --build
```

Når oppstarten er ferdig, åpner du:

- Frontend: <http://localhost:3000>
- API: <http://localhost:8080/api/tickets>

Første bygg kan ta et par minutter. Senere oppstarter er normalt raskere fordi
Docker gjenbruker byggelag.

Stopp applikasjonen med `Ctrl+C`. Hvis den startet i bakgrunnen med
`docker compose up --build -d`, stoppes den slik:

```powershell
docker compose down
```

### Data i Docker

Compose monterer prosjektmappen `./data` inn i backend-containeren. CSV-filen
ligger derfor på vertsmaskinen i:

```text
data/support-tickets.csv
```

Data beholdes når containerne stoppes, fjernes eller bygges på nytt. For å
starte med tomme data, stopp applikasjonen og slett bare denne filen:

```powershell
Remove-Item .\data\support-tickets.csv
```

Ved neste oppstart opprettes filen automatisk med riktig CSV-header.

## Reserve: manuell oppstart

Bruk denne metoden dersom Docker Desktop ikke er tilgjengelig.

### Forutsetninger

- Java 21 eller nyere.
- Maven 3.9 eller nyere.
- Node.js 22 LTS eller nyere og npm.

### 1. Start backend

Åpne et PowerShell-vindu:

```powershell
cd backend
mvn spring-boot:run
```

Backend starter på <http://localhost:8080>.

### 2. Start frontend

Åpne et nytt PowerShell-vindu:

```powershell
cd frontend
npm ci
npm run dev
```

Åpne <http://localhost:3000> i nettleseren.

Backend tillater kall fra standard frontend-adresse `http://localhost:3000`.
For en annen frontend-adresse kan `FRONTEND_ORIGIN` settes før backend startes.

## Testing

Kjør backend-testene:

```powershell
cd backend
mvn test
```

Testpakken dekker:

- Opprettelse med servergenerert ID, tidspunkt og startstatus `NEW`.
- CSV-persistens på tvers av repository-instanser.
- Oppdatering av lagret status.
- Oppstart av Spring-konteksten, inkludert wiring mellom controller, tjeneste
  og CSV-repository.

For frontend kan TypeScript-kontrollen kjøres slik:

```powershell
cd frontend
.\node_modules\.bin\tsc.cmd --noEmit
```

## API

| Metode | Endepunkt | Formål |
| --- | --- | --- |
| `GET` | `/api/tickets` | Hent alle henvendelser. |
| `POST` | `/api/tickets` | Opprett henvendelse. |
| `PATCH` | `/api/tickets/{id}/status` | Endre status. |

Full request-/response-kontrakt og feilformat er dokumentert i
[API_CONTRACT.md](API_CONTRACT.md).

## Tekniske valg

| Valg | Begrunnelse |
| --- | --- |
| Next.js + TypeScript | Rask, enkel UI-utvikling med typesikker API-klient. |
| Spring Boot + Java | Tydelig REST-lag, validering og en velkjent struktur for forretningslogikk. |
| CSV | Null ekstern infrastruktur, lett å inspisere i demo og oppfyller behovet for lokal persistens. |
| Repository-abstraksjon | Holder API og domenelogikk uavhengig av lagringsmotor; PostgreSQL kan legges til senere. |
| Apache Commons CSV | Håndterer komma, anførselstegn og linjeskift korrekt i tekstfelt. |
| Docker Compose | Reproduserbar lokal oppstart på tvers av maskiner med én kommando. |

## Avgrensninger

- Løsningen er laget for lokal demo, én instans og liten datamengde.
- CSV har ikke transaksjoner eller robust samtidighetskontroll på tvers av
  flere backend-instanser.
- Ingen innlogging, tilgangsstyring, sletting, redigering, søk eller filtrering.
- Frontend-avhengighetene har to kjente moderate PostCSS-funn fra `npm audit`.
  Audit-databasen tilbyr ikke en trygg oppgradering for disse; ikke kjør
  `npm audit fix --force` uten å vurdere endringen separat.

## Demo-sjekkliste

1. Start løsningen med `docker compose up --build`.
2. Åpne frontend på <http://localhost:3000>.
3. Opprett en henvendelse og verifiser at den vises med status **Ny**.
4. Endre status, for eksempel til **Under behandling**.
5. Stopp og start Compose-stacken på nytt.
6. Oppdater siden og vis at henvendelsen og endret status fortsatt finnes.

## Dokumentasjon

- [Spesifikasjon](SPEC.md)
- [API-kontrakt](API_CONTRACT.md)
