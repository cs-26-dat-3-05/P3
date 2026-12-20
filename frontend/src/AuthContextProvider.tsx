import { createContext, useContext, useEffect, useState, type Dispatch, type ReactNode, type SetStateAction } from "react";

type AuthContextType = {
    isAuthenicated: boolean | undefined,
    setisAuthenticated: Dispatch<SetStateAction<boolean | undefined>> 
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export default function AuthContextProvider({ children }: { children: ReactNode}){
    const [isAuthenicated, setisAuthenticated] = useState<boolean | undefined> (undefined)

    useEffect(()=>{
        async function checkAuth(){
            const response = await fetch("http://localhost:8080/auth/controller", {
                credentials: "include"
            });
            if(response.status == 200){
                setisAuthenticated(true)
                console.log("Auth status:", response.status);
                console.log("URL:", response.url);
                console.log("Body:", await response.text());
                return true;
            }
            else{
                setisAuthenticated(false)
                console.log("Auth status:", response.status);
                console.log("URL:", response.url);
                console.log("Body:", await response.text());
                return false
            }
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