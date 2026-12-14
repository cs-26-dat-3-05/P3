import styled from "styled-components";

const Correspondence = styled.div.attrs({ className: "box" })`
  border: var(--border);
  background-color: var(--background-color);
  color: var(--primary-color);
  max-width: 100%;
  box-sizing: border-box;
  min-height: 650px;
  box-shadow: var(--shadow-sm);
  && {
    padding: 0;
  }

  #correspondanceTitle {
    padding: 16px 20px;
    display: flex;
    justify-content: space-between;
    background: var(--background-table);
    color: var(--secondary-color);
    align-items: center;
    flex-wrap: wrap;
    margin-top: 0;
    border-bottom: var(--border-sm);
  }

  .titleLeft p {
    margin-top: 0;
  }

  #correspondanceTitle hr {
    width: 100%;
  }

  #correspondance {
    margin-bottom: 0;
    padding: 16px 20px;
  }

  #possibleReplies {
    margin-top: 20px;
    padding: 16px 20px;
    & fieldset {
      margin: 0;
    }
  }

  details p {
    padding: 12px;
    white-space: pre-wrap;
  }

  .Emails {
    display: flex;
    gap: 24px;
    border-bottom: 1px solid #bcbcbc;
    color: var(--label-color);
  }
  .emailContext {
    flex: 1;
    min-width: 0;
  }
  .emailBadge {
    border: var(--border-sm);
    width: 44px;
    height: 44px;
    display: flex;
    justify-content: center;
    align-items: center;
    margin-top: 15px;
    flex-shrink: 0;
  }
`;

const DetailWrapper = styled.div`
  width: 100%;
  background-color: #f1eded;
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

const Badge = styled.span`
  font-size: 11px;
  padding: 4px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.18);
  color: var(--secondary-color);
`;
function EmailCorrespondence(props: { theEmails: emailsObject }) {
  // props are just preliminary defined untill we establish connection between frontend and mailserver //
  // Also the types of objects are also suggesting //

  return (
    <Correspondence>
      <HeaderContainer>
        <div>
          <p className="label">Korrenspondance med arrangør</p>
          <HeaderTitle>EMAILTRÅD</HeaderTitle>
        </div>

        <Badge className="titleRight">
          {props.theEmails.AllEmailsArray.length} EMAILS
        </Badge>
      </HeaderContainer>
      <div id="correspondance">
        {props.theEmails.AllEmailsArray.map((Email, index) => (
          <div key={`KeyEmail${index}`} className="Emails">
            <div className="emailBadge">UD</div>

            <div className="emailContext">
              <p>
                {Email.mailStatus} - {Email.mailType}
              </p>
              <p>
                {Email.date.toLocaleString("da-DK", {
                  day: "numeric",
                  month: "numeric",
                  year: "numeric",
                })}
                , kl.{" "}
                {Email.date.toLocaleString("da-DK", {
                  hour: "2-digit",
                  minute: "2-digit",
                })}{" "}
                - Til {Email.receiver}
              </p>
              <p>{Email.note}</p>
              <br></br>
              <details>
                <summary>Vis Emailbesked</summary>
                <DetailWrapper>
                  <p>{Email.emailBody}</p>
                </DetailWrapper>
              </details>
              <br></br>
              <br></br>
            </div>
          </div>
        ))}
      </div>
      <div id="possibleReplies">
        <fieldset>
          <p>
            Ingen svar modtaget. Hvis arrangøren svarer, vises svaret her med
            afsender, tidspunkt og besked.
          </p>
        </fieldset>
      </div>
    </Correspondence>
  );
}

export default EmailCorrespondence;

export type email = {
  mailType: string;
  mailStatus: string;
  receiver: string;
  sender: string;
  date: Date;
  note: string;
  emailBody: string;
};

export type emailsObject = {
  AllEmailsArray: email[];
};
