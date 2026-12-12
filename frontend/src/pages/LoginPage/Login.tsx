

export default function Login(){
    async function loginHandler(){
        window.location.replace("http://localhost:8080/auth/login");
    }

    return (
        <>
            <h1> Tryk på knappen for at logge ind med din Microsoft account</h1>
            <button onClick={loginHandler}>Klik her!</button>
        </>
    )
}