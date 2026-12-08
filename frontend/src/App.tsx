import { Routes, Route } from "react-router";
import Header from "./components/Header";
import CasePage from "./pages/CasePage";
import { OverviewPage } from "./pages/OverviewPage";
import Login from "./pages/LoginPage/login";


export default function App() {
  return (
    <>
      <Header />
      <main className="page">
        <Routes>
          <Route path="/" element={<Login />}></Route>
          <Route path="/dashboard" element={<OverviewPage />} />
          <Route path="/cases/:caseId" element={<CasePage />} />
        </Routes>
      </main>
    </>
  );
}
