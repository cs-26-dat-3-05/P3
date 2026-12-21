import { useEffect, useState } from "react";
import { useParams } from "react-router";
import type { FormEvent } from "react";
import type { Case, UpdateCaseDetails } from "../../api/cases";
import CaseCards from "../../components/CaseCards";
import CaseDetails from "../../components/CaseDetails";
import Emails from "../../components/Emails/IndexEmail";
import { useCase } from "../../hooks/useCase";
import {
  useCaseDetails,
  useUpdateCaseDetails,
} from "../../hooks/useCaseDetails";
import { useOrganizer } from "../../hooks/useOrganizer";
import { useUpdateCaseStatus } from "../../hooks/useCaseStatus";
import { useNotes } from "../../hooks/useNotes";
import { STATUS_MAP } from "../../constants/caseStatus";
import { formatOrganizerId } from "../../utils/format";
import {
  BackLink,
  PageHeader,
  CaseMeta,
  CaseTitle,
  EditButton,
  DialogBackdrop,
  EditDialog,
  DialogHeader,
  EditForm,
  EditField,
  AccountFields,
  DialogActions,
  FormError,
  Tabs,
  Tab,
} from "./style";

type TabKey = "sagsoversigt" | "email";

const STATUSES_BEFORE_BANK_DETAILS: Case["status"][] = [
  "REGISTERED",
  "ORGANIZER_IDENTIFIED",
  "BANK_DETAILS_REQUESTED",
];

// Danish accounts have a 4 digit registration number and an account number of up to 10 digits
const REG_NR_LENGTH = 4;
const ACCOUNT_NR_MAX_LENGTH = 10;

const digitsOnly = (value: string) => value.replace(/\D/g, "");

const sanitizeRegistrationNumber = (value: string) =>
  digitsOnly(value).slice(0, REG_NR_LENGTH);

const sanitizeAccountNumber = (value: string) =>
  digitsOnly(value).slice(0, ACCOUNT_NR_MAX_LENGTH);

const SANITIZERS: Partial<
  Record<keyof UpdateCaseDetails, (value: string) => string>
> = {
  correctRegistrationNumber: sanitizeRegistrationNumber,
  correctAccountNumber: sanitizeAccountNumber,
};

/** Removes invalid characters if the field is part of the account */
const sanitizeField = (field: keyof UpdateCaseDetails, value: string) =>
  SANITIZERS[field]?.(value) ?? value;

const sanitizeDraft = (draft: UpdateCaseDetails): UpdateCaseDetails => ({
  ...draft,
  correctRegistrationNumber: sanitizeRegistrationNumber(
    draft.correctRegistrationNumber,
  ),
  correctAccountNumber: sanitizeAccountNumber(draft.correctAccountNumber),
});

/** Returns an error message, or null if the account is valid */
const validateAccountFields = (draft: UpdateCaseDetails): string | null => {
  const reg = draft.correctRegistrationNumber;
  const account = draft.correctAccountNumber;

  if (reg && reg.length !== REG_NR_LENGTH) {
    return `Registreringsnummeret skal være ${REG_NR_LENGTH} cifre.`;
  }
  if (Boolean(reg) !== Boolean(account)) {
    return "Indtast både registreringsnummer og kontonummer eller lad begge felter være tomme.";
  }
  return null;
};

/** The page for a single case, including the dialog for editing its details */
export default function CasePage() {
  const { caseId } = useParams();
  const id = Number(caseId);
  const [activeTab, setActiveTab] = useState<TabKey>("sagsoversigt");
  const [editing, setEditing] = useState(false);
  const [draft, setDraft] = useState<UpdateCaseDetails | null>(null);
  const [validationError, setValidationError] = useState<string | null>(null);
  const [dirtyFields, setDirtyFields] = useState<
    Partial<Record<keyof UpdateCaseDetails, boolean>>
  >({});

  const { caseData, loading, error } = useCase(id);
  const { details, loading: detailsLoading } = useCaseDetails(id);
  const { organizer, loading: organizerLoading } = useOrganizer(
    caseData?.organizerId,
  );
  const updateDetails = useUpdateCaseDetails(id);
  const updateStatus = useUpdateCaseStatus(id);
  const { notes } = useNotes(id);

  // fills in saved values that load after the dialog is opened, but keeps what the user has typed
  useEffect(() => {
    if (!editing || !caseData || detailsLoading || organizerLoading) return;
    setDraft((current) => {
      if (!current) return current;
      return {
        correctRegistrationNumber: dirtyFields.correctRegistrationNumber
          ? current.correctRegistrationNumber
          : sanitizeRegistrationNumber(
              details?.correctRegistrationNumber ?? "",
            ),
        correctAccountNumber: dirtyFields.correctAccountNumber
          ? current.correctAccountNumber
          : sanitizeAccountNumber(details?.correctAccountNumber ?? ""),
        contact: dirtyFields.contact
          ? current.contact
          : (details?.contact ?? organizer?.contact ?? ""),
        email: dirtyFields.email
          ? current.email
          : (details?.email ?? organizer?.email ?? ""),
        phone: dirtyFields.phone
          ? current.phone
          : (details?.phone ?? organizer?.phone ?? ""),
      };
    });
  }, [
    editing,
    caseData,
    detailsLoading,
    organizerLoading,
    details,
    organizer,
    dirtyFields,
  ]);

  if (!Number.isFinite(id)) return <p>Ugyldigt sags-id</p>;
  if (loading) return <p>Indlæser…</p>;
  if (error || !caseData) return <p>Kunne ikke hente sagen</p>;

  const statusLabel = STATUS_MAP[caseData.status]?.label ?? caseData.status;

  const openEditor = () => {
    setDirtyFields({});
    setValidationError(null);
    setDraft({
      correctRegistrationNumber: sanitizeRegistrationNumber(
        details?.correctRegistrationNumber ?? "",
      ),
      correctAccountNumber: sanitizeAccountNumber(
        details?.correctAccountNumber ?? "",
      ),
      contact: details?.contact ?? organizer?.contact ?? "",
      email: details?.email ?? organizer?.email ?? "",
      phone: details?.phone ?? organizer?.phone ?? "",
    });
    updateDetails.reset();
    updateStatus.reset();
    setEditing(true);
  };

  const saveDetails = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    if (!draft) return;

    const cleaned = sanitizeDraft(draft);
    const problem = validateAccountFields(cleaned);
    if (problem) {
      setValidationError(problem);
      return;
    }

    setValidationError(null);
    updateDetails.mutate(cleaned, {
      onSuccess: () => {
        const hasBankDetails = Boolean(
          cleaned.correctRegistrationNumber && cleaned.correctAccountNumber,
        );
        // don't move the case back if it's already past this step
        const shouldAdvance =
          hasBankDetails &&
          STATUSES_BEFORE_BANK_DETAILS.includes(caseData.status);

        if (!shouldAdvance) {
          setEditing(false);
          return;
        }

        updateStatus.mutate(
          { status: "BANK_DETAILS_RECEIVED" },
          { onSuccess: () => setEditing(false) },
        );
      },
    });
  };

  const saving = updateDetails.isPending || updateStatus.isPending;

  const updateDraft = (field: keyof UpdateCaseDetails, value: string) => {
    const cleanValue = sanitizeField(field, value);
    setDirtyFields((current) => ({ ...current, [field]: true }));
    setValidationError(null);
    setDraft((current) =>
      current ? { ...current, [field]: cleanValue } : current,
    );
  };

  return (
    <>
      <BackLink to="/dashboard">← Tilbage til oversigt</BackLink>

      <PageHeader>
        <div>
          <CaseMeta>
            {formatOrganizerId(caseData.organizerId)} [ {statusLabel.toUpperCase()} ]
          </CaseMeta>
          <CaseTitle>{caseData.organizerName ?? "Ukendt arrangør"}</CaseTitle>
        </div>
        <EditButton type="button" onClick={openEditor}>
          REDIGÉR OPLYSNINGER
        </EditButton>
      </PageHeader>

      <CaseCards caseData={caseData} details={details} />

      {editing && draft && (
        <DialogBackdrop
          role="presentation"
          onMouseDown={(event) => {
            if (event.target === event.currentTarget) setEditing(false);
          }}
        >
          <EditDialog
            role="dialog"
            aria-modal="true"
            aria-labelledby="edit-case-details-title"
          >
            <DialogHeader>
              <h2 id="edit-case-details-title">Redigér oplysninger</h2>
            </DialogHeader>
            <EditForm onSubmit={saveDetails}>
              <AccountFields>
                <EditField>
                  Korrekt registreringsnummer
                  <input
                    value={draft.correctRegistrationNumber}
                    inputMode="numeric"
                    autoComplete="off"
                    placeholder="1234"
                    onChange={(event) =>
                      updateDraft(
                        "correctRegistrationNumber",
                        event.target.value,
                      )
                    }
                  />
                </EditField>
                <EditField>
                  Korrekt kontonummer
                  <input
                    value={draft.correctAccountNumber}
                    inputMode="numeric"
                    autoComplete="off"
                    placeholder="0012345678"
                    onChange={(event) =>
                      updateDraft("correctAccountNumber", event.target.value)
                    }
                  />
                </EditField>
              </AccountFields>
              <EditField>
                Kontaktperson
                <input
                  value={draft.contact}
                  maxLength={255}
                  onChange={(event) =>
                    updateDraft("contact", event.target.value)
                  }
                />
              </EditField>
              <EditField>
                E-mail
                <input
                  type="email"
                  value={draft.email}
                  maxLength={320}
                  onChange={(event) => updateDraft("email", event.target.value)}
                />
              </EditField>
              <EditField>
                Telefon
                <input
                  type="tel"
                  value={draft.phone}
                  maxLength={50}
                  onChange={(event) => updateDraft("phone", event.target.value)}
                />
              </EditField>
              {(detailsLoading || organizerLoading) && (
                <FormError>Indlæser gemte oplysninger…</FormError>
              )}
              {validationError && <FormError>{validationError}</FormError>}
              {updateDetails.isError && (
                <FormError>
                  {updateDetails.error instanceof Error
                    ? updateDetails.error.message
                    : "Oplysningerne kunne ikke gemmes. Prøv igen."}
                </FormError>
              )}
              {updateStatus.isError && (
                <FormError>
                  Oplysningerne er gemt, men status kunne ikke opdateres. Prøv
                  igen.
                </FormError>
              )}
              <DialogActions>
                <button type="button" onClick={() => setEditing(false)}>
                  Annullér
                </button>
                <button
                  type="submit"
                  disabled={saving || detailsLoading || organizerLoading}
                >
                  {saving ? "GEMMER…" : "GEM"}
                </button>
              </DialogActions>
            </EditForm>
          </EditDialog>
        </DialogBackdrop>
      )}

      <Tabs>
        <Tab
          $active={activeTab === "sagsoversigt"}
          onClick={() => setActiveTab("sagsoversigt")}
        >
          SAGSOVERSIGT
        </Tab>
        <Tab
          $active={activeTab === "email"}
          onClick={() => setActiveTab("email")}
        >
          EMAIL
        </Tab>
      </Tabs>

      {activeTab === "sagsoversigt" && (
        <CaseDetails caseData={caseData} notes={notes} />
      )}
      {activeTab === "email" && <Emails caseId={id} />}
    </>
  );
}
