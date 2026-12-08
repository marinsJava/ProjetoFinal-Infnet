// Validações do front. Espelham as regras do backend (Carro.java) para
// dar retorno imediato; o backend continua sendo a validação definitiva.
export const LIMITES = { texto: 60, anoMin: 1886, anoMax: 2100, potenciaMax: 3000 }

const CAMPOS_TEXTO = [
    ['modelo', 'O modelo', 'obrigatório'],
    ['fabricante', 'O fabricante', 'obrigatório'],
    ['pais', 'O país', 'obrigatório'],
    ['cor', 'A cor', 'obrigatória'],
]

function inteiro(valor) {
    const texto = String(valor ?? '').trim()
    return /^\d+$/.test(texto) ? Number(texto) : null
}

/** Retorna { campo: mensagem }. Objeto vazio = formulário válido. */
export function validarCarro(valores) {
    const erros = {}

    for (const [campo, rotulo, adjetivo] of CAMPOS_TEXTO) {
        const texto = String(valores[campo] ?? '').trim()
        if (!texto) erros[campo] = `${rotulo} é ${adjetivo}`
        else if (texto.length > LIMITES.texto) erros[campo] = `${rotulo} deve ter no máximo ${LIMITES.texto} caracteres`
    }

    const ano = inteiro(valores.ano)
    if (ano === null) erros.ano = 'Informe o ano com números inteiros'
    else if (ano < LIMITES.anoMin || ano > LIMITES.anoMax)
        erros.ano = `O ano deve estar entre ${LIMITES.anoMin} e ${LIMITES.anoMax}`

    const potencia = inteiro(valores.cavalosDePotencia)
    if (potencia === null) erros.cavalosDePotencia = 'Informe a potência com números inteiros'
    else if (potencia < 1 || potencia > LIMITES.potenciaMax)
        erros.cavalosDePotencia = `A potência deve estar entre 1 e ${LIMITES.potenciaMax} cv`

    return erros
}

/** Converte os valores do formulário (strings) no JSON que a API espera. */
export function montarCarro(valores) {
    return {
        modelo: valores.modelo.trim(),
        fabricante: valores.fabricante.trim(),
        pais: valores.pais.trim(),
        cor: valores.cor.trim(),
        ano: Number(valores.ano),
        cavalosDePotencia: Number(valores.cavalosDePotencia),
    }
}

/** Valida os filtros de busca. Retorna mensagem de erro ou null. */
export function validarFiltros(filtros) {
    const valores = Object.values(filtros).map((v) => v.trim())
    if (valores.every((v) => v === '')) return 'Preencha pelo menos um campo para buscar.'
    if (valores.some((v) => v.length > LIMITES.texto))
        return `Cada filtro deve ter no máximo ${LIMITES.texto} caracteres.`
    return null
}
