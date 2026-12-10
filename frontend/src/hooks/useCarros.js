import { useCallback, useEffect, useRef, useState } from 'react'
import { buscarCarros, listarCarros } from '../services/api'

export function useCarros(tamanhoPagina = 10) {
    const [carros, setCarros] = useState([])
    const [total, setTotal] = useState(0)
    const [pagina, setPagina] = useState(0)
    const [filtros, setFiltros] = useState(null)
    const [carregando, setCarregando] = useState(true)
    const [erro, setErro] = useState(null)
    const [chaveBusca, setChaveBusca] = useState(0)
    const ultimaRequisicao = useRef(0)

    const carregar = useCallback(async () => {
        const minha = ++ultimaRequisicao.current
        const atual = () => minha === ultimaRequisicao.current
        setCarregando(true)
        setErro(null)
        try {
            if (filtros) {
                const resultado = await buscarCarros(filtros)
                if (!atual()) return
                setCarros(resultado)
                setTotal(resultado.length)
            } else {
                const resultado = await listarCarros({ page: pagina, size: tamanhoPagina })
                if (!atual()) return
                setCarros(resultado.carros)
                setTotal(resultado.total)
            }
        } catch (falha) {
            if (atual()) setErro(falha.message)
        } finally {
            if (atual()) setCarregando(false)
        }
    }, [pagina, filtros, tamanhoPagina])

    useEffect(() => { carregar() }, [carregar])

    const buscar = (novosFiltros) => { setFiltros(novosFiltros); setPagina(0) }
    const limparBusca = () => { setFiltros(null); setPagina(0) }

    const irParaInicio = async () => {
        if (filtros !== null || pagina !== 0) {
            limparBusca() // o efeito acima recarrega sozinho
            setChaveBusca((k) => k + 1)
        } else {
            await carregar()
        }
    }

    const aposExcluir = async () => {
        if (carros.length === 1 && pagina > 0) setPagina(pagina - 1)
        else await carregar()
    }

    return {
        carros, total, pagina, filtros, carregando, erro, chaveBusca,
        tamanhoPagina, setErro, recarregar: carregar,
        buscar, limparBusca, irParaPagina: setPagina, irParaInicio, aposExcluir,
    }
}
