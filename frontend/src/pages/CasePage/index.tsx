import { useEffect, useState } from "react";
import { useParams } from "react-router";
import type { FormEvent } from "react";
import type { UpdateCaseDetails } from "../../api/cases";
import CaseCards from "../../components/CaseCards";
import CaseDetails from "../../components/CaseDetails";
import Emails from "../../components/Emails/IndexEmail";
import { useCase } from "../../hooks/useCase";
import {
  useCaseDetails,
  useUpdateCaseDetails,
} from "../../hooks/useCaseDetails";
import { useOrganizer } from "../../hooks/useOrganizer";
import { useNotes } from "../../hooks/useNotes";
import { STATUS_MAP } from "../../constants/caseStatus";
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

export default function CasePage() {
  const { caseId } = useParams();
  const id = Number(caseId);
  const [activeTab, setActiveTab] = useState<TabKey>("sagsoversigt");
  const [editing, setEditing] = useState(false);
  const [draft, setDraft] = useState<UpdateCaseDetails | null>(null);
  const [dirtyFields, setDirtyFields] = useState<
    Partial<Record<keyof UpdateCaseDetails, boolean>>
  >({});

  const { caseData, loading, error } = useCase(id);
  const { details, loading: detailsLoading } = useCaseDetails(id);
  const { organizer, loading: organizerLoading } = useOrganizer(
    Number(caseData?.organizerId),
  );
  const updateDetails = useUpdateCaseDetails(id);
  const { notes } = useNotes(id);

  useEffect(() => {
    if (!editing || !caseData || detailsLoading || organizerLoading) return;
    setDraft((current) => {
      if (!current) return current;
      return {
        correctRegistrationNumber: dirtyFields.correctRegistrationNumber
          ? current.correctRegistrationNumber
          : details?.correctRegistrationNumber ?? "",
        correctAccountNumber: dirtyFields.correctAccountNumber
          ? current.correctAccountNumber
          : details?.correctAccountNumber ?? "",
        contact: dirtyFields.contact
          ? current.contact
          : details?.contact ?? organizer?.contact ?? "",
        email: dirtyFields.email
          ? current.email
          : details?.email ?? organizer?.email ?? "",
        phone: dirtyFields.phone
          ? current.phone
          : details?.phone ?? organizer?.phone ?? "",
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
    setDraft({
      correctRegistrationNumber: details?.correctRegistrationNumber ?? "",
      correctAccountNumber: details?.correctAccountNumber ?? "",
      contact: details?.contact ?? organizer?.contact ?? "",
      email: details?.email ?? organizer?.email ?? "",
      phone: details?.phone ?? organizer?.phone ?? "",
    });
    updateDetails.reset();
    setEditing(true);
  };

  const saveDetails = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    if (!draft) return;
    updateDetails.mutate(draft, {
      onSuccess: () => setEditing(false),
    });
  };

  const updateDraft = (field: keyof UpdateCaseDetails, value: string) => {
    setDirtyFields((current) => ({ ...current, [field]: true }));
    setDraft((current) => (current ? { ...current, [field]: value } : current));
  };

  return (
    <>
      <BackLink to="/">← Tilbage til oversigt</BackLink>

      <PageHeader>
        <div>
          <CaseMeta>
            RP-{caseData.organizerId} [ {statusLabel.toUpperCase()} ]
          </CaseMeta>
          <CaseTitle>{caseData.organizerName ?? "Ukendt arrangør"}</CaseTitle>
        </div>
        <EditButton
          type="button"
          onClick={openEditor}
        >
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
                    maxLength={30}
                    onChange={(event) =>
                      updateDraft("correctRegistrationNumber", event.target.value)
                    }
                  />
                </EditField>
                <EditField>
                  Korrekt kontonummer
                  <input
                    value={draft.correctAccountNumber}
                    maxLength={30}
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
                  onChange={(event) => updateDraft("contact", event.target.value)}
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
              {updateDetails.isError && (
                <FormError>
                  {updateDetails.error instanceof Error
                    ? updateDetails.error.message
                    : "Oplysningerne kunne ikke gemmes. Prøv igen."}
                </FormError>
              )}
              <DialogActions>
                <button type="button" onClick={() => setEditing(false)}>
                  Annullér
                </button>
                <button
                  type="submit"
                  disabled={
                    updateDetails.isPending || detailsLoading || organizerLoading
                  }
                >
                  {updateDetails.isPending ? "GEMMER…" : "GEM"}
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
      {activeTab === "email" && <Emails />}
    </>
  );
}
