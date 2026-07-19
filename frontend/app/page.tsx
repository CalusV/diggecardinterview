"use client";

import { useEffect, useState } from "react";
import {
  createTicket,
  getTickets,
  statusLabels,
  TicketStatus,
  SupportTicket,
  updateTicketStatus,
} from "../lib/api";

const initialForm = { title: "", description: "", customerName: "" };

export default function Home() {
  const [tickets, setTickets] = useState<SupportTicket[]>([]);
  const [form, setForm] = useState(initialForm);
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    getTickets()
      .then(setTickets)
      .catch((requestError: unknown) => setError(messageFrom(requestError)))
      .finally(() => setIsLoading(false));
  }, []);

  async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    setIsSubmitting(true);
    try {
      const ticket = await createTicket(form);
      setTickets((current) => [ticket, ...current]);
      setForm(initialForm);
    } catch (requestError) {
      setError(messageFrom(requestError));
    } finally {
      setIsSubmitting(false);
    }
  }

  async function handleStatusChange(id: string, status: TicketStatus) {
    setError(null);
    try {
      const updated = await updateTicketStatus(id, status);
      setTickets((current) => current.map((ticket) => (ticket.id === id ? updated : ticket)));
    } catch (requestError) {
      setError(messageFrom(requestError));
    }
  }

  return (
    <main>
      <header className="page-header">
        <div>
          <p className="eyebrow">Diggecard · Support</p>
          <h1>Supporthenvendelser</h1>
          <p className="page-intro">Registrer, følg opp og løs kundehenvendelser.</p>
        </div>
        <div className="ticket-count" aria-label={`${tickets.length} registrerte henvendelser`}>
          <strong>{tickets.length}</strong>
          <span>registrert{tickets.length === 1 ? "" : "e"}</span>
        </div>
      </header>

      <section className="panel create-panel" aria-labelledby="new-ticket-heading">
        <div className="section-heading">
          <div>
            <p className="section-kicker">Ny sak</p>
            <h2 id="new-ticket-heading">Registrer en henvendelse</h2>
          </div>
          <p>Alle felter er påkrevd.</p>
        </div>
        <form onSubmit={handleSubmit}>
          <div className="form-row">
            <label>
              Tittel
              <input placeholder="Kortet fungerer ikke" value={form.title} onChange={(event) => setForm({ ...form, title: event.target.value })} required maxLength={120} />
            </label>
            <label>
              Kundenavn
              <input placeholder="Ola Nordmann" value={form.customerName} onChange={(event) => setForm({ ...form, customerName: event.target.value })} required maxLength={120} />
            </label>
          </div>
          <label>
            Beskrivelse
            <textarea placeholder="Beskriv hva kunden trenger hjelp med …" value={form.description} onChange={(event) => setForm({ ...form, description: event.target.value })} required maxLength={2000} />
          </label>
          <div className="form-actions">
            <button type="submit" disabled={isSubmitting}>{isSubmitting ? "Lagrer …" : "Opprett henvendelse"}</button>
          </div>
        </form>
      </section>

      <section className="panel tickets-panel" aria-labelledby="ticket-list-heading">
        <div className="section-heading">
          <div>
            <p className="section-kicker">Oversikt</p>
            <h2 id="ticket-list-heading">Registrerte henvendelser</h2>
          </div>
          {!isLoading && <p>{tickets.length === 0 ? "Ingen åpne saker" : `${tickets.length} sak${tickets.length === 1 ? "" : "er"}`}</p>}
        </div>
        {error && <p className="error" role="alert">{error}</p>}
        {isLoading ? <p>Laster …</p> : tickets.length === 0 ? <p>Ingen henvendelser er registrert ennå.</p> : (
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th scope="col">Henvendelse</th>
                  <th scope="col">Kunde</th>
                  <th scope="col">Opprettet</th>
                  <th scope="col">Status</th>
                </tr>
              </thead>
              <tbody>
                {tickets.map((ticket) => (
                  <tr key={ticket.id}>
                    <td data-label="Henvendelse" className="ticket-details">
                      <strong>{ticket.title}</strong>
                      <span>{ticket.description}</span>
                    </td>
                    <td data-label="Kunde">{ticket.customerName}</td>
                    <td data-label="Opprettet" className="created-at">{new Date(ticket.createdAt).toLocaleString("nb-NO", { dateStyle: "medium", timeStyle: "short" })}</td>
                    <td data-label="Status">
                      <div className="status-control">
                        <span className={`status-badge status-${ticket.status.toLowerCase()}`}>{statusLabels[ticket.status]}</span>
                        <label className="sr-only" htmlFor={`status-${ticket.id}`}>Endre status for {ticket.title}</label>
                        <select id={`status-${ticket.id}`} value={ticket.status} onChange={(event) => handleStatusChange(ticket.id, event.target.value as TicketStatus)}>
                          {(Object.keys(statusLabels) as TicketStatus[]).map((status) => <option key={status} value={status}>{statusLabels[status]}</option>)}
                        </select>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </main>
  );
}

function messageFrom(error: unknown) {
  return error instanceof Error ? error.message : "Noe gikk galt. Prøv igjen.";
}
