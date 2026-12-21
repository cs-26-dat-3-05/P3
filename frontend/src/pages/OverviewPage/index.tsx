import { useNavigate } from "react-router";
import KpiCards from "../../components/KpiCard";
import Sagsoversigt from "../../components/Sagsoversigt/index";
import { Heading } from "./style";
import { useAuth } from "../../AuthContextProvider";
import { authApi } from "../../api/auth";

/** The dashboard with key figures and all cases */
export function OverviewPage() {
  const navigate = useNavigate();

  const authObject = useAuth();
  const AuthSetter = authObject?.setisAuthenticated;

  async function LogOutHandler() {
    try {
      await authApi.logout();
      AuthSetter?.(false);
      navigate("/");
    } catch (e) {
      console.log(e);
    }
  }

  return (
    <>
      <button onClick={LogOutHandler}>Log ud</button>
      <Heading>Aktive sager</Heading>
      <KpiCards />
      <Sagsoversigt />
    </>
  );
}
