import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { buscarPerfil, definirAoExpirarSessao, login, logout } from '../services/api'
import { useInactivityLogout } from '../hooks/useInactivityLogout'
import { lerExpiracao, lerToken, limparToken, salvarToken, tokenExpirado } from '../services/auth'

const AuthContext = createContext(null)
const INATIVIDADE_MS = 15 * 60 * 1000
const MSG_EXPIROU = 'Sua sessão expirou. Faça login novamente.'

export function AuthProvider({ children }) {
    const [usuario, setUsuario] = useState(null)
    const [verificando, setVerificando] = useState(true)
    const [aviso, setAviso] = useState(null)

    const sair = useCallback((motivo = null, { notificarServidor = true } = {}) => {
        const token = lerToken()
        limparToken()
        setUsuario(null)
        setAviso(motivo)
        if (notificarServidor && token) logout(token).catch(() => {}) // melhor esforço
    }, [])

    useEffect(() => {
        definirAoExpirarSessao(() => sair(MSG_EXPIROU, { notificarServidor: false }))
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
        const timer = setTimeout(() => sair(MSG_EXPIROU, { notificarServidor: false }), espera)
        return () => clearTimeout(timer)
    }, [usuario, sair])

    useInactivityLogout(Boolean(usuario), INATIVIDADE_MS, () => sair('Sessão encerrada por inatividade.'))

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
