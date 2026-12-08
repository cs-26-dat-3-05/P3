import styled from "styled-components";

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
function EmailBox() {
  function SendMessageHandler(e: any) {
    // Can't find what the name of the type of object is ??? //
    e.preventDefault();

    const modtagerInput =
      document.querySelector<HTMLInputElement>("#modtagerInput")?.value;
    const emneInput =
      document.querySelector<HTMLInputElement>("#emneInput")?.value;
    const beskedInput =
      document.querySelector<HTMLTextAreaElement>("#beskedInput")?.value;

    console.log(modtagerInput);
    console.log(emneInput);
    console.log(beskedInput);

    // define for later when we have integrated frontend with backend //
  }

  return (
    <>
      <EmailSendBox className="EmailMessage">
        <HeaderContainer>
          <HeaderTitle>Send Email</HeaderTitle>
        </HeaderContainer>
        <form onSubmit={SendMessageHandler}>
          <MailLabel>
            MODTAGER
            <input type="text" id="modtagerInput" minLength={1} required />
          </MailLabel>
          <br></br>
          <MailLabel>
            EMNE
            <input type="text" id="emneInput" minLength={1} required />
          </MailLabel>
          <br></br>
          <MailLabel>
            BESKED
            <textarea
              rows={25}
              cols={45}
              id="beskedInput"
              minLength={1}
              required
            ></textarea>
          </MailLabel>

          <ButtonContainer>
            <button type="submit">SEND EMAIL</button>
          </ButtonContainer>
        </form>
      </EmailSendBox>
    </>
  );
}

export default EmailBox;
