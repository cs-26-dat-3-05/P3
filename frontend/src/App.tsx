import { Routes, Route } from "react-router";
import Header from "./components/Header";
import CasePage from "./pages/CasePage";
import { OverviewPage } from "./pages/OverviewPage";
import Login from "./pages/LoginPage/Login";
import AuthContextProvider from "./AuthContextProvider";
import ProtectedRoutes from "./ProtectedRoutes";

export default function App() {
  return (
    <>
      <Header />
      <main className="page">
        <AuthContextProvider>
          <Routes>
            <Route path="/" element={<Login />}></Route>
            <Route
              path="/dashboard"
              element={
                <ProtectedRoutes>
                  <OverviewPage />
                </ProtectedRoutes>
              }
            />
            <Route
              path="/cases/:caseId"
              element={
                <ProtectedRoutes>
                  <CasePage />
                </ProtectedRoutes>
              }
            />
          </Routes>
        </AuthContextProvider>
      </main>
    </>
  );
}
