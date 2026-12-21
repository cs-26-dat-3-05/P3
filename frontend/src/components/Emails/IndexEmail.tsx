import styled from "styled-components";
import EmailBox from "./SendMail";
import EmailCorrespondence from "./EmailCorrespondence";
import type { emailsObject } from "./EmailCorrespondence";
import { useMails } from "../../hooks/useMails";
import type { CaseMailEntry } from "../../api/cases";

const Combined = styled.div`
  display: grid;
  grid-template-columns: 3fr 2fr;
  gap: 24px;
  margin-top: 24px;
  margin-bottom: 48px;
`;

type EmailRow = emailsObject["AllEmailsArray"][number];

const statusText: Record<CaseMailEntry["mailStatus"], string> = {
  SUCCESS: "AFSENDT",
  FAIL: "FEJLET",
  RECEIVED: "MODTAGET",
};

/** Converts a mail from the backend to the texts shown on the page */
function toEmailRow(mail: CaseMailEntry): EmailRow {
  return {
    mailType: mail.direction === "OUTGOING" ? "UDGÅENDE" : "INDGÅENDE",
    mailStatus: statusText[mail.mailStatus],
    receiver: mail.recipient,
    sender: mail.sender,
    date: new Date(mail.sentAt ?? mail.createdAt),
    note: mail.subject,
    emailBody: mail.body,
  };
}

interface EmailLayoutProps {
  caseId: number;
}

/** The mail tab of a case: its mails and a form to send a new one */
function EmailLayout({ caseId }: EmailLayoutProps) {
  const { mails, loading, error } = useMails(caseId);

  const theEmails: emailsObject = {
    AllEmailsArray: mails.map(toEmailRow),
  };

  function renderMails() {
    if (loading) return <p>Henter mails...</p>;
    if (error) return <p>Kunne ikke hente mails.</p>;
    return <EmailCorrespondence theEmails={theEmails} />;
  }

  return (
    <Combined>
      {renderMails()}
      <EmailBox caseId={caseId} />
    </Combined>
  );
}

export default EmailLayout;
