import { lerToken, limparToken } from './auth'

const BASE_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api'
const TIMEOUT_MS = 8000

export class ApiError extends Error {
    constructor(message, { status = 0, fieldErrors = {} } = {}) {
        super(message)
        this.name = 'ApiError'
        this.status = status
        this.fieldErrors = fieldErrors
    }
}

const MENSAGENS = {
    403: 'Você não tem permissão para realizar esta ação.',
    404: 'Registro não encontrado. Ele pode ter sido removido.',
    409: 'Este registro foi alterado por outra pessoa. Recarregue os dados.',
    500: 'Erro interno no servidor. Tente novamente em instantes.',
}

let aoExpirarSessao = null
export function definirAoExpirarSessao(funcao) {
    aoExpirarSessao = funcao
}

async function lerCorpoDeErro(response) {
    try {
        return await response.json()
    } catch {
        return null
    }
}

async function request(path, { headers = {}, body, auth = true, ...options } = {}) {
    const controller = new AbortController()
    const timer = setTimeout(() => controller.abort(), TIMEOUT_MS)

    const token = auth ? lerToken() : null
    const cabecalhos = { 'Content-Type': 'application/json', ...headers }
    if (token) cabecalhos.Authorization = `Bearer ${token}`

    let response
    try {
        response = await fetch(`${BASE_URL}${path}`, {
            ...options,
            body: body !== undefined ? JSON.stringify(body) : undefined,
            headers: cabecalhos,
            signal: controller.signal,
        })
    } catch (e) {
        if (e.name === 'AbortError') {
            throw new ApiError('O servidor demorou demais para responder. Tente novamente.')
        }
        throw new ApiError('Não foi possível conectar à API. Confira se o backend está rodando.')
    } finally {
        clearTimeout(timer)
    }

    if (response.status === 401 && auth) {
        limparToken()
        aoExpirarSessao?.()
        throw new ApiError('Sua sessão expirou. Faça login novamente.', { status: 401 })
    }

    if (!response.ok) {
        const erro = await lerCorpoDeErro(response)
        const mensagem =
            erro?.message ?? MENSAGENS[response.status] ?? `Falha na requisição (erro ${response.status}).`
        throw new ApiError(mensagem, { status: response.status, fieldErrors: erro?.errors ?? {} })
    }
    return response
}

async function lerJson(response) {
    try {
        return await response.json()
    } catch {
        throw new ApiError('A API devolveu uma resposta inválida.')
    }
}

export async function listarCarros({ page = 0, size = 10 } = {}) {
    const response = await request('/carros', {
        headers: { page: String(page), size: String(size) },
    })
    return {
        carros: await lerJson(response),
        total: Number(response.headers.get('X-Total-Count') ?? 0),
    }
}

export async function buscarCarros({ modelo, fabricante, pais }) {
    const headers = {}
    if (modelo) headers.modelo = modelo
    if (fabricante) headers.fabricante = fabricante
    if (pais) headers.pais = pais
    return lerJson(await request('/carros/search', { headers }))
}

export async function buscarCarro(id) {
    return lerJson(await request(`/carros/${id}`))
}

export async function criarCarro(carro) {
    return lerJson(await request('/carros', { method: 'POST', body: carro }))
}

export async function atualizarCarro(id, carro) {
    return lerJson(await request(`/carros/${id}`, { method: 'PUT', body: carro }))
}

export async function excluirCarro(id) {
    await request(`/carros/${id}`, { method: 'DELETE' }) // 204 sem corpo
}

export async function login(email, password) {
    const response = await request('/usuarios/login', { method: 'POST', body: { email, password }, auth: false })
    const dados = await lerJson(response)
    if (!dados.token) throw new ApiError('A API devolveu uma resposta inválida.')
    return dados.token
}

export async function buscarPerfil() {
    return lerJson(await request('/usuarios/my-profile'))
}

export async function logout(token) {
    await request('/usuarios/logout', {
        method: 'POST',
        auth: false,
        headers: { Authorization: `Bearer ${token}` },
    })
}
