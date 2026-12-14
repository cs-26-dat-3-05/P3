import { Link } from "react-router";
import styled from "styled-components";

export const BackLink = styled(Link)`
  display: inline-block;
  font-size: 12px;
  color: var(--primary-color);
  text-decoration: none;
  margin-bottom: 24px;
`;

export const PageHeader = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
`;

export const CaseMeta = styled.p`
  margin: 0;
  font-size: 11px;
  color: #999;
  letter-spacing: 1px;
`;

export const CaseTitle = styled.h1`
  margin: 4px 0 0;
  font-size: 32px;
`;

export const EditButton = styled.button.attrs({ className: "box" })`
  && {
    background: var(--background-color);
    padding: 12px 20px;
    font-size: 12px;
    font-family: inherit;
    cursor: pointer;
  }
`;

export const DialogBackdrop = styled.div`
  position: fixed;
  inset: 0;
  z-index: 20;
  display: grid;
  place-items: center;
  padding: 20px;
  background: rgba(0, 0, 0, 0.45);
`;

export const EditDialog = styled.div.attrs({ className: "box" })`
  && {
    width: min(560px, 100%);
    max-height: calc(100vh - 40px);
    overflow-y: auto;
    padding: 0;
    background: var(--background-color);
  }
`;

export const DialogHeader = styled.div`
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 22px;
  color: var(--secondary-color);
  background: var(--background-table);

  h2 {
    margin: 0;
    font-size: 16px;
    text-transform: uppercase;
  }
`;

export const EditForm = styled.form`
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 22px;
`;

export const EditField = styled.label`
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 13px;

  input {
    box-sizing: border-box;
    width: 100%;
    padding: 10px 12px;
    border: 1px solid #bcbcbc;
    border-radius: 2px;
    font: inherit;
  }
`;

export const AccountFields = styled.div`
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 12px;

  @media (max-width: 480px) {
    grid-template-columns: 1fr;
  }
`;

export const DialogActions = styled.div`
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 6px;

  button {
    padding: 10px 16px;
    border: 1px solid #bcbcbc;
    background: var(--background-color);
    font: inherit;
    cursor: pointer;
  }

  button[type="submit"] {
    border-color: var(--primary-color);
    color: white;
    background: var(--primary-color);
  }

  button:disabled {
    cursor: wait;
    opacity: 0.7;
  }
`;

export const FormError = styled.p`
  margin: 0;
  color: #b42318;
  font-size: 13px;
`;

export const Tabs = styled.div`
  display: flex;
  gap: 32px;
  border-bottom: 1px solid #ccc;
  margin: 24px 0;
`;

export const Tab = styled.button<{ $active: boolean }>`
  background: none;
  border: none;
  padding: 8px 0;
  cursor: pointer;
  font-family: inherit;
  font-size: 13px;
  color: var(--primary-color);

  ${({ $active }) =>
    $active &&
    `
        font-weight: bold;
        border-bottom: 3px solid var(--primary-color);
        margin-bottom: -1px;
    `}
`;
