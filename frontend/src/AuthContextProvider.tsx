import { createContext, useContext, useEffect, useState, type Dispatch, type ReactNode, type SetStateAction } from "react";
import { authApi } from "./api/auth";

type AuthContextType = {
    isAuthenicated: boolean | undefined,
    setisAuthenticated: Dispatch<SetStateAction<boolean | undefined>> 
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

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

export function useAuth(){
        const context = useContext(AuthContext);
        return context;
    }