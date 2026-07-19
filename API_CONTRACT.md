# API-kontrakt

Base URL lokalt: `http://localhost:8080`

Alle endepunkter bruker JSON og prefikset `/api`.

## Ressurs: SupportTicket

```ts
type TicketStatus = "NEW" | "IN_PROGRESS" | "RESOLVED";

type SupportTicket = {
  id: string;             // UUID
  title: string;
  description: string;
  customerName: string;
  createdAt: string;      // ISO-8601, UTC
  status: TicketStatus;
};
```

## `GET /api/tickets`

Henter alle henvendelser, sortert med nyeste først.

**Suksess: `200 OK`**

```json
[
  {
    "id": "5e112c8e-fcc8-4a43-bd2b-1065bb2e65a3",
    "title": "Kortet fungerer ikke",
    "description": "Betalingen blir avvist i appen.",
    "customerName": "Ola Nordmann",
    "createdAt": "2026-07-19T10:30:00Z",
    "status": "NEW"
  }
]
```

## `POST /api/tickets`

Oppretter en henvendelse. `id`, `createdAt` og `status` genereres av backend.

**Request**

```json
{
  "title": "Kortet fungerer ikke",
  "description": "Betalingen blir avvist i appen.",
  "customerName": "Ola Nordmann"
}
```

**Suksess: `201 Created`**

Responsen er et `SupportTicket`-objekt. `Location`-header peker på den
opprettede ressursen.

## `PATCH /api/tickets/{id}/status`

Oppdaterer status for en eksisterende henvendelse.

**Request**

```json
{
  "status": "IN_PROGRESS"
}
```

**Suksess: `200 OK`**

Responsen er det oppdaterte `SupportTicket`-objektet.

## Feilformat

Alle forventede feil svarer med dette formatet:

```json
{
  "status": 400,
  "error": "VALIDATION_ERROR",
  "message": "Tittel må være mellom 1 og 120 tegn.",
  "field": "title"
}
```

| Tilfelle | HTTP-status | `error` |
| --- | --- | --- |
| Valideringsfeil / ugyldig UUID | `400` | `VALIDATION_ERROR` |
| Henvendelse finnes ikke | `404` | `TICKET_NOT_FOUND` |
| Lagringsfeil | `500` | `STORAGE_ERROR` |
