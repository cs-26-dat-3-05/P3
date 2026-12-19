import { createGlobalStyle } from "styled-components";

/*
 * HOW TO USE
 *
 * Farver / variabler:
 *   color: var(--primary-color);
 *   border: var(--border);
 *
 * Global klasse i TSX:
 *   <div className="box">...</div>
 *
 * Global klasse på styled-component:
 *   const Card = styled.div.attrs({ className: "box" })`...`;
 *
 * Side wrapper med padding
 *   <main className="page">...</main>
 *
 * Klasser: box, label
 */

const GlobalStyles = createGlobalStyle`
  :root {
    --primary-color: #333;
    --secondary-color: #fff;
    --label-color: #000;
    --background-color: #ffffff;
    --background-table: #2F62D1;
    --font-main: 'Helvetica Neue', sans-serif;

    /* Border style */
    --ink-shadow: #8c8c8c;
    --border: 2px solid var(--primary-color);
    --border-sm: 1.5px solid var(--primary-color);
    --shadow: 4px 4px 0 var(--ink-shadow);
    --shadow-sm: 2px 2px 0 var(--ink-shadow);

    --background-gradient: repeating-linear-gradient(-45deg, var(--background-color) 0px, var(--background-color) 8px, #ddd 8px, #ddd 9px);
  }

  body {
    margin: 0 2rem;
    padding: 0;
    background-color: var(--background-color);
    font-family: var(--font-main);
    box-sizing: border-box;
  }
  .box {
    background-color: var(--paper);
    border: var(--border);
    box-shadow: var(--shadow);
    padding: 8px;
  }
  .label{
    color: var(--label-color);
    margin: 0;
    font-size: 11px;
    text-transform: uppercase;
  }
`;
export default GlobalStyles;
