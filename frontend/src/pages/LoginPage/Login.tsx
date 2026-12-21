import { authApi } from "../../api/auth";

/** The login page */
export default function Login(){
    return (
        <>
            <h1> Tryk på knappen for at logge ind med din Microsoft account</h1>
            <button onClick={authApi.login}>Klik her!</button>
        </>
    )
}