import { useState } from 'react'
import { validarFiltros } from '../services/validation'

const VAZIO = { modelo: '', fabricante: '', pais: '' }

export default function SearchBar({ onSearch, onClear }) {
    const [filtros, setFiltros] = useState(VAZIO)
    const [erro, setErro] = useState(null)

    const atualizar = (campo) => (e) => {
        setFiltros((atual) => ({ ...atual, [campo]: e.target.value }))
        setErro(null)
    }

    const enviar = (e) => {
        e.preventDefault()
        const problema = validarFiltros(filtros)
        if (problema) return setErro(problema)
        onSearch({
            modelo: filtros.modelo.trim(),
            fabricante: filtros.fabricante.trim(),
            pais: filtros.pais.trim(),
        })
    }

    const limpar = () => {
        setFiltros(VAZIO)
        setErro(null)
        onClear()
    }

    return (
        <form className="search" onSubmit={enviar} noValidate>
            <input aria-label="Modelo" placeholder="Modelo" value={filtros.modelo} onChange={atualizar('modelo')} />
            <input aria-label="Fabricante" placeholder="Fabricante" value={filtros.fabricante} onChange={atualizar('fabricante')} />
            <input aria-label="País" placeholder="País" value={filtros.pais} onChange={atualizar('pais')} />
            <button type="submit">Buscar</button>
            <button type="button" className="ghost" onClick={limpar}>Limpar</button>
            {erro && <p className="field-error full" role="alert">{erro}</p>}
        </form>
    )
}
