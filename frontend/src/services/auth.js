const CHAVE = 'cars.token'

export function lerToken() {
    try { return sessionStorage.getItem(CHAVE) } catch { return null }
}

export function salvarToken(token) {
    try { sessionStorage.setItem(CHAVE, token) } catch { /* armazenamento indisponível */ }
}

export function limparToken() {
    try { sessionStorage.removeItem(CHAVE) } catch { /* armazenamento indisponível */ }
}

export function lerExpiracao(token) {
    try {
        const payload = token.split('.')[1]
        const base64 = payload.replace(/-/g, '+').replace(/_/g, '/')
        const { exp } = JSON.parse(atob(base64.padEnd(Math.ceil(base64.length / 4) * 4, '=')))
        return typeof exp === 'number' ? exp * 1000 : null
    } catch {
        return null
    }
}

export function tokenExpirado(token, agora = Date.now()) {
    if (!token) return true
    const exp = lerExpiracao(token)
    return exp === null || agora >= exp - 5000
}
