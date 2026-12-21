import { useState } from "react";
import type { FormEvent } from "react";
import styled from "styled-components";
import { useSendMail } from "../../hooks/useMails";

const EmailSendBox = styled.div.attrs({ className: "box" })`
  border: var(--border);
  background-color: var(--background-color);
  color: var(--primary-color);
  max-width: 100%;
  min-height: 620px;
  && {
    padding: 0;
  }

  h3 {
    margin-top: 0;
  }

  hr {
    margin-bottom: 20px;
  }

  input,
  textarea {
    box-sizing: border-box;
    border: var(--border-sm);
    background-color: var(--background-color);
    box-shadow: var(--shadow-sm);
    padding: 10px;
    font-size: 14px;
  }

  textarea {
    height: 180px;
    resize: vertical;
  }

  button {
    width: 100%;
    padding: 14px;
    background-color: var(--primary-color);
    color: white;
    border: var(--border-sm);
    box-shadow: var(--shadow-sm);
    cursor: pointer;
  }

  button:disabled {
    opacity: 0.6;
    cursor: default;
  }
`;

const HeaderContainer = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: var(--border-sm);
  background: var(--background-table);
`;

const HeaderTitle = styled.p`
  color: var(--secondary-color);
  margin: 4px 0px 0px;
  font-weight: bold;
`;

const MailLabel = styled.label`
  padding: 16px 20px;
  font-size: 14px;
  color: var(--label-color);
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 10px;
  font-size: 12px;
`;

const ButtonContainer = styled.div`
  padding: 16px 20px;
`;

const ErrorText = styled.p`
  color: var(--error-color, #c0392b);
  margin: 0 20px;
  font-size: 12px;
`;

interface EmailBoxProps {
  caseId: number;
}

/** Form for sending a mail on a case */
function EmailBox({ caseId }: EmailBoxProps) {
  const [to, setTo] = useState("");
  const [subject, setSubject] = useState("");
  const [body, setBody] = useState("");

  const sendMail = useSendMail(caseId);

  // the backend also saves mails that couldn't be sent
  const savedButNotSent = sendMail.data?.mailStatus === "FAIL";

  function sendMessageHandler(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();

    sendMail.mutate(
      { to, subject, body },
      {
        onSuccess: (mail) => {
          if (mail.mailStatus !== "FAIL") {
            setTo("");
            setSubject("");
            setBody("");
          }
        },
      },
    );
  }

  return (
    <EmailSendBox className="EmailMessage">
      <HeaderContainer>
        <HeaderTitle>Send Email</HeaderTitle>
      </HeaderContainer>
      <form onSubmit={sendMessageHandler}>
        <MailLabel>
          MODTAGER
          <input
            type="email"
            value={to}
            onChange={(e) => setTo(e.target.value)}
            maxLength={254}
            required
          />
        </MailLabel>
        <br />
        <MailLabel>
          EMNE
          <input
            type="text"
            value={subject}
            onChange={(e) => setSubject(e.target.value)}
            maxLength={254}
            required
          />
        </MailLabel>
        <br />
        <MailLabel>
          BESKED
          <textarea
            rows={25}
            cols={45}
            value={body}
            onChange={(e) => setBody(e.target.value)}
            maxLength={10000}
            required
          ></textarea>
        </MailLabel>

        {sendMail.isError && (
          <ErrorText>Mailen kunne ikke sendes. Prøv igen.</ErrorText>
        )}
        {savedButNotSent && (
          <ErrorText>Mailen blev gemt, men kunne ikke sendes.</ErrorText>
        )}

        <ButtonContainer>
          <button type="submit" disabled={sendMail.isPending}>
            {sendMail.isPending ? "SENDER..." : "SEND EMAIL"}
          </button>
        </ButtonContainer>
      </form>
    </EmailSendBox>
  );
}

export default EmailBox;
