import styled from "styled-components";

export const Container = styled.section.attrs({ className: "box" })`
  && {
    width: 100%;
    padding: 0;
    background: var(--background-color);
  }
`;

export const OverviewHeader = styled.header`
  height: 64px;
  box-sizing: border-box;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--background-table);
  color: var(--secondary-color);

  h2 {
    margin: 0;
    font:
      700 15px Arial,
      sans-serif;
  }
  span {
    padding: 4px 12px;
    border-radius: 999px;
    background: rgba(255, 255, 255, 0.18);
  }
`;

export const Filters = styled.div`
  display: grid;
  grid-template-columns: 1.2fr 0.86fr 0.86fr 0.86fr;
  gap: 14px;
  padding: 16px 20px 18px;
  border-bottom: 1px solid #e2e6ee;

  label {
    display: grid;
    gap: 6px;
    color: #5f6673;
    font-weight: 700;
    font-size: 10px;
  }
  input,
  select {
    width: 100%;
    height: 54px;
    box-sizing: border-box;
    border: 2px solid #1a1a1a;
    border-radius: 0;
    padding: 0 14px;
    color: #333;
    background: #fff;
    font:
      14px "Courier New",
      monospace;
  }
  input:focus,
  select:focus {
    outline: none;
    border-color: #2f62d1;
    box-shadow: 0 0 0 3px rgba(47, 98, 209, 0.25);
  }
  @media (max-width: 760px) {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  @media (max-width: 460px) {
    grid-template-columns: 1fr;
  }
`;

export const TableWrap = styled.div`
  max-height: 520px;
  overflow: auto;
`;

export const CaseTable = styled.table`
  width: 100%;
  min-width: 1150px;
  border-collapse: collapse;
  table-layout: fixed;
  th,
  td {
    text-align: left;
    border-bottom: 1px solid #e2e6ee;
  }
  th {
    position: sticky;
    top: 0;
    z-index: 1;
    height: 44px;
    padding: 0 20px;
    border-bottom: 1px solid #e2e6ee;
    background: #eef3fd;
    font-size: 11px;
    font-weight: 700;
    color: #1e3f8a;
    box-shadow: inset 0 -2px 0 #1a1a1a;
  }
  td {
    height: 76px;
    padding: 0 20px;
    font-size: 13px;
  }
  th:nth-child(1) {
    width: 20%;
  }
  th:nth-child(2) {
    width: 10%;
  }
  th:nth-child(3) {
    width: 16%;
  }
  th:nth-child(4) {
    width: 15%;
  }
  th:nth-child(5) {
    width: 9%;
  }
  th:nth-child(6) {
    width: 18%;
  }
  th:nth-child(7) {
    width: 9%;
  }
`;

export const CaseName = styled.div`
  font-weight: 700;
  span {
    display: block;
    margin-top: 5px;
    color: #5f5f5f;
    font-weight: 400;
  }
`;

export const StatusCell = styled.div`
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
`;
export const ActionNote = styled.span`
  color: #777;
  font-size: 9px;
  font-weight: bold;
  text-transform: uppercase;
  padding-left: 12px;
`;
export const Status = styled.span`
  display: inline-block;
  max-width: 100%;
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  white-space: nowrap;
  padding: 5px 10px;
  border: 1px solid #d5d9e0;
  border-radius: 999px;
  background: var(--background-color);
`;

export const Progress = styled.div`
  color: #5f6673;
  font-size: 12px;
  div {
    height: 8px;
    border: none;
    border-radius: 999px;
    overflow: hidden;
    background: #dce6fa;
    margin-top: 7px;
  }
  span {
    display: block;
    height: 100%;
    background: var(--background-table);
  }
`;

export const CaseRow = styled.tr<{ $attention: boolean }>`
  cursor: pointer;
  background: ${({ $attention }) =>
    $attention ? "var(--background-gradient)" : "var(--background-color)"};
`;
export const FilterSelect = styled.select`
  cursor: pointer;
`;
