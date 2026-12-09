import { useState } from 'react'
import { AuthProvider, useAuth } from './context/AuthContext'
import LoginForm from './components/LoginForm'
import Profile from './components/Profile'
import Catalogo from './Catalogo'

function Conteudo() {
    const { usuario, verificando, isAdmin, sair } = useAuth()
    const [verPerfil, setVerPerfil] = useState(false)

    return (
        <>
            <header className="topbar">
                <div>
                    <h1>ACME Carros</h1>
                    <p>Catálogo conectado à API Spring Boot</p>
                </div>
                {usuario && (
                    <div className="userbar">
                        <button className="link" onClick={() => setVerPerfil(true)}>{usuario.nome}</button>
                        <span className="tag">{usuario.role}</span>
                        <button className="ghost small light" onClick={() => { setVerPerfil(false); sair() }}>Sair</button>
                    </div>
                )}
            </header>

            {verificando ? (
                <main><p className="count">Verificando sessão…</p></main>
            ) : !usuario ? (
                <main><LoginForm /></main>
            ) : verPerfil ? (
                <main><Profile usuario={usuario} onBack={() => setVerPerfil(false)} /></main>
            ) : (
                <Catalogo podeEditar={isAdmin} />
            )}
        </>
    )
}

export default function App() {
    return (
        <AuthProvider>
            <Conteudo />
        </AuthProvider>
    )
}
