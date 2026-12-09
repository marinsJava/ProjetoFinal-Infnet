import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { buscarPerfil, definirAoExpirarSessao, login } from '../services/api'
import { lerExpiracao, lerToken, limparToken, salvarToken, tokenExpirado } from '../services/auth'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
    const [usuario, setUsuario] = useState(null)
    const [verificando, setVerificando] = useState(true)
    const [aviso, setAviso] = useState(null)

    const sair = useCallback((motivo = null) => {
        limparToken()
        setUsuario(null)
        setAviso(motivo)
    }, [])

    useEffect(() => {
        definirAoExpirarSessao(() => sair('Sua sessão expirou. Faça login novamente.'))
        return () => definirAoExpirarSessao(null)
    }, [sair])

    useEffect(() => {
        const token = lerToken()
        if (!token || tokenExpirado(token)) {
            limparToken()
            setVerificando(false)
            return
        }
        buscarPerfil()
            .then(setUsuario)
            .catch(() => limparToken())
            .finally(() => setVerificando(false))
    }, [])

    useEffect(() => {
        if (!usuario) return undefined
        const exp = lerExpiracao(lerToken() ?? '')
        if (exp === null) return undefined
        const espera = Math.max(0, exp - Date.now())
        const timer = setTimeout(() => sair('Sua sessão expirou. Faça login novamente.'), espera)
        return () => clearTimeout(timer)
    }, [usuario, sair])

    const entrar = useCallback(async (email, senha) => {
        const token = await login(email, senha)
        salvarToken(token)
        try {
            setUsuario(await buscarPerfil())
            setAviso(null)
        } catch (falha) {
            limparToken()
            throw falha
        }
    }, [])

    const valor = useMemo(
        () => ({ usuario, verificando, aviso, entrar, sair, isAdmin: usuario?.role === 'ADMIN' }),
        [usuario, verificando, aviso, entrar, sair]
    )
    return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>
}

export function useAuth() {
    const contexto = useContext(AuthContext)
    if (!contexto) throw new Error('useAuth precisa estar dentro de <AuthProvider>')
    return contexto
}
