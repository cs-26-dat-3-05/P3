import { api } from "./client";

export interface BankAccount {
  id: number;
  registrationNumber: string;
  accountNumber: string;
  eventDefault: boolean;
  active: boolean;
}

export interface OrganizerEvent {
  id: number;
  name: string;
  bankAccountId: number;
}

/** An organizer from Place2Book */
export interface Organizer {
  id: number;
  name: string;
  email: string;
  contact: string;
  phone: string;
  cvr: string;
  bankAccounts: BankAccount[];
  events: OrganizerEvent[];
}

export const organizerApi = {
  /** GET /api/organizers/{id} */
  getById: (id: number) => api.get<Organizer>(`/organizers/${id}`),
};
