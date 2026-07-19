const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

export type TicketStatus = "NEW" | "IN_PROGRESS" | "RESOLVED";

export type SupportTicket = {
  id: string;
  title: string;
  description: string;
  customerName: string;
  createdAt: string;
  status: TicketStatus;
};

export type CreateTicketInput = Pick<SupportTicket, "title" | "description" | "customerName">;

export const statusLabels: Record<TicketStatus, string> = {
  NEW: "Ny",
  IN_PROGRESS: "Under behandling",
  RESOLVED: "Løst",
};

export async function getTickets(): Promise<SupportTicket[]> {
  return request<SupportTicket[]>("/api/tickets");
}

export async function createTicket(input: CreateTicketInput): Promise<SupportTicket> {
  return request<SupportTicket>("/api/tickets", { method: "POST", body: JSON.stringify(input) });
}

export async function updateTicketStatus(id: string, status: TicketStatus): Promise<SupportTicket> {
  return request<SupportTicket>(`/api/tickets/${id}/status`, { method: "PATCH", body: JSON.stringify({ status }) });
}

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const response = await fetch(`${API_URL}${path}`, {
    ...init,
    headers: { "Content-Type": "application/json", ...init.headers },
  });
  if (!response.ok) {
    const error = await response.json().catch(() => null) as { message?: string } | null;
    throw new Error(error?.message ?? "Tjenesten kunne ikke fullføre forespørselen.");
  }
  return response.json() as Promise<T>;
}
