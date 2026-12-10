import { Navigate, useNavigate } from "react-router";
import KpiCards from "../../components/KpiCard";
import Sagsoversigt from "../../components/Sagsoversigt/Sagsoversigt";
import { Heading } from "./style";
import { useAuth } from "../../AuthContextProvider";

export function OverviewPage() {
  const navigate = useNavigate();

  const authObject = useAuth();
  const AuthSetter = authObject?.setisAuthenticated;


    async function LogOutHandler(){
      try{
      // fetch csrf token, it will ne necessary to avoid a csrf error since the logout will require an POST request //
      const csrfResponseJSON = await fetch("http://localhost:8080/csrf", {
        method: "GET",
        credentials: "include"
      });
      const csrfResponse = await csrfResponseJSON.text()
      console.log(csrfResponse);
    
      const LogOutRequest = await fetch("http://localhost:8080/logout", {
        method: "POST",
        credentials: "include",
        headers: {"X-CSRF-TOKEN": csrfResponse}
      })
      console.log("Logout status:", LogOutRequest.status);
        if(LogOutRequest.ok){
          if(AuthSetter){
            AuthSetter(false);
          }
          navigate("/");
      }
      else{
        console.log("Log out failed");
      }
    }
    catch(e){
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
