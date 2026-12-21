import { createContext, useContext, useEffect, useState, type Dispatch, type ReactNode, type SetStateAction } from "react";
import { authApi } from "./api/auth";

type AuthContextType = {
    isAuthenicated: boolean | undefined, // undefined until the login check is done
    setisAuthenticated: Dispatch<SetStateAction<boolean | undefined>> 
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

/** Checks if the user is logged in and shares the result with the rest of the app */
export default function AuthContextProvider({ children }: { children: ReactNode}){
    const [isAuthenicated, setisAuthenticated] = useState<boolean | undefined> (undefined)

    useEffect(()=>{
        async function checkAuth(){
            setisAuthenticated(await authApi.isLoggedIn());
        }

        checkAuth();
    }, [])

    return (
        <AuthContext.Provider value={{isAuthenicated, setisAuthenticated}}>
            {children}
        </AuthContext.Provider>
    )
}

/** The login state and a function to change it */
export function useAuth(){
        const context = useContext(AuthContext);
        return context;
    }