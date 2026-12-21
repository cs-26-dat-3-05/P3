import { api } from "./client";

/** A returned payout that has to be paid out again. Fields are null if the organizer is unknown */
export interface Case {
  id: number;
  status:
    | "REGISTERED"
    | "ORGANIZER_IDENTIFIED"
    | "BANK_DETAILS_REQUESTED"
    | "BANK_DETAILS_RECEIVED"
    | "RETRANSFERRED";
  organizerId: string | null;
  organizerName: string | null;
  transactionId: number;
  eventId: string | null;
  rejectedRegistrationNumber: string | null;
  rejectedAccountNumber: string | null;
  amount: number;
  createdAt: string;
  requiresAction: boolean;
}

/** An entry in the status history of a case */
export interface CaseHistoryEntry {
  id: number;
  caseId: number;
  status: Case["status"];
  performedBy: string;
  createdAt: string;
}

/** The corrected details of a case. Fields are null until they have been entered */
export interface CaseDetails {
  caseId: number;
  correctRegistrationNumber: string | null;
  correctAccountNumber: string | null;
  contact: string | null;
  email: string | null;
  phone: string | null;
}

/** Fields can be empty but not null */
export interface UpdateCaseDetails {
  correctRegistrationNumber: string;
  correctAccountNumber: string;
  contact: string;
  email: string;
  phone: string;
}

/** Who made the change is set by the backend from the logged in user */
export interface UpdateCaseStatus {
  status: Case["status"];
}

export type MailDirection = "OUTGOING" | "INCOMING";
/** RECEIVED is used for incoming mails */
export type MailStatus = "FAIL" | "SUCCESS" | "RECEIVED";

/** A mail sent or received on a case */
export interface CaseMailEntry {
  id: number;
  caseId: number;
  messageId: string;
  inReplyTo: string | null;
  sender: string;
  direction: MailDirection;
  subject: string;
  body: string;
  recipient: string;
  createdAt: string;
  sentAt: string | null;
  mailStatus: MailStatus;
  mailHogId: string | null;
}

export interface SendMailRequest {
  to: string;
  subject: string;
  body: string;
}

export const casesApi = {
  /** GET /api/cases */
  getAll: () => api.get<Case[]>("/cases"),
  /** GET /api/cases/{id} */
  getById: (id: number) => api.get<Case>(`/cases/${id}`),
  /** GET /api/cases/{id}/history */
  getHistory: (id: number) =>
    api.get<CaseHistoryEntry[]>(`/cases/${id}/history`),
  /** GET /api/cases/{id}/details */
  getDetails: (id: number) => api.get<CaseDetails>(`/cases/${id}/details`),
  /** PUT /api/cases/{id}/details */
  updateDetails: (id: number, details: UpdateCaseDetails) =>
    api.put<CaseDetails>(`/cases/${id}/details`, details),
  /** PATCH /api/cases/{id}/status */
  updateStatus: (id: number, body: UpdateCaseStatus) =>
    api.patch<Case>(`/cases/${id}/status`, body),
  /** GET /api/cases/{id}/mails */
  getMails: (id: number) => api.get<CaseMailEntry[]>(`/cases/${id}/mails`),
  /** POST /api/cases/{id}/mails */
  sendMail: (id: number, mail: SendMailRequest) =>
    api.post<CaseMailEntry>(`/cases/${id}/mails`, mail),
};
