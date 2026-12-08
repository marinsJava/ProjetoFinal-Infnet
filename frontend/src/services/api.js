// Camada de acesso à API. Os componentes nunca chamam fetch direto:
// quando a autenticação JWT chegar (etapa de segurança), só este arquivo muda.
const BASE_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api'
const TIMEOUT_MS = 8000

/** Erro padronizado: sempre traz uma mensagem pronta para o usuário. */
export class ApiError extends Error {
  constructor(message, { status = 0, fieldErrors = {} } = {}) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.fieldErrors = fieldErrors // { campo: 'mensagem' } vindo do backend (400)
  }
}

const MENSAGENS = {
  404: 'Registro não encontrado. Ele pode ter sido removido.',
  500: 'Erro interno no servidor. Tente novamente em instantes.',
}

async function lerCorpoDeErro(response) {
  try {
    return await response.json()
  } catch {
    return null // resposta sem JSON
  }
}

async function request(path, { headers = {}, body, ...options } = {}) {
  const controller = new AbortController()
  const timer = setTimeout(() => controller.abort(), TIMEOUT_MS)

  let response
  try {
    response = await fetch(`${BASE_URL}${path}`, {
      ...options,
      body: body !== undefined ? JSON.stringify(body) : undefined,
      headers: { 'Content-Type': 'application/json', ...headers },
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

// A API recebe page/size e os filtros por HEADERS, não por query string.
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
