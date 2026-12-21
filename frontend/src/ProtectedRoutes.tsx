import type { ReactNode } from "react";
import { useAuth } from "./AuthContextProvider";
import { Navigate } from "react-router";

/** Shows the page if the user is logged in, otherwise sends them to the login page */
export default function ProtectedRoutes({ children }: { children: ReactNode}){
    const auth = useAuth();
    const isAuthenicated = auth?.isAuthenicated; 

    if (isAuthenicated === undefined) {
        return <div>Loading...</div>;
    }

    if(isAuthenicated == false){
        return <Navigate to="/"></Navigate>
    }
    else{
        return <>{children}</>
    }
}