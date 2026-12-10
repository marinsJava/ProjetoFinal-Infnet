import { useState } from 'react'
import { validarCarro, montarCarro, houveAlteracao, LIMITES } from '../services/validation'

const CAMPOS = [
    { nome: 'modelo', rotulo: 'Modelo', tipo: 'text' },
    { nome: 'fabricante', rotulo: 'Fabricante', tipo: 'text' },
    { nome: 'pais', rotulo: 'País', tipo: 'text' },
    { nome: 'cor', rotulo: 'Cor', tipo: 'text' },
    { nome: 'ano', rotulo: 'Ano', tipo: 'text', inputMode: 'numeric' },
    { nome: 'cavalosDePotencia', rotulo: 'Potência (cv)', tipo: 'text', inputMode: 'numeric' },
]

function valoresIniciais(carro) {
    return {
        modelo: carro?.modelo ?? '',
        fabricante: carro?.fabricante ?? '',
        pais: carro?.pais ?? '',
        cor: carro?.cor ?? '',
        ano: carro?.ano ?? '',
        cavalosDePotencia: carro?.cavalosDePotencia ?? '',
    }
}

export default function CarForm({ carro, onSubmit, onCancel }) {
    const [valores, setValores] = useState(() => valoresIniciais(carro))
    const [erros, setErros] = useState({})
    const [erroGeral, setErroGeral] = useState(null)
    const [enviando, setEnviando] = useState(false)

    const atualizar = (campo) => (e) => {
        setValores((atual) => ({ ...atual, [campo]: e.target.value }))
        setErros((atual) => ({ ...atual, [campo]: undefined }))
    }

    const enviar = async (e) => {
        e.preventDefault()
        setErroGeral(null)

        const encontrados = validarCarro(valores)
        if (Object.keys(encontrados).length > 0) {
            setErros(encontrados)
            return
        }

        const dados = montarCarro(valores)
        if (carro && !houveAlteracao(carro, dados)) {
            setErroGeral('Nenhuma alteração foi feita. Altere algum campo ou cancele.')
            return
        }

        setEnviando(true)
        try {
            await onSubmit(carro ? { ...dados, version: carro.version } : dados)
        } catch (falha) {
            setErros(falha.fieldErrors ?? {})
            setErroGeral(falha.message)
        } finally {
            setEnviando(false)
        }
    }

    return (
        <form className="car-form" onSubmit={enviar} noValidate>
            <h2>{carro ? `Editar ${carro.modelo}` : 'Novo carro'}</h2>

            <div className="form-grid">
                {CAMPOS.map(({ nome, rotulo, tipo, inputMode }) => (
                    <label key={nome}>
                        {rotulo}
                        <input
                            type={tipo}
                            inputMode={inputMode}
                            maxLength={tipo === 'text' && !inputMode ? LIMITES.texto : undefined}
                            value={valores[nome]}
                            onChange={atualizar(nome)}
                            aria-invalid={erros[nome] ? 'true' : 'false'}
                            aria-describedby={erros[nome] ? `erro-${nome}` : undefined}
                        />
                        {erros[nome] && <span id={`erro-${nome}`} className="field-error">{erros[nome]}</span>}
                    </label>
                ))}
            </div>

            {erroGeral && <p className="error" role="alert">{erroGeral}</p>}

            <div className="actions">
                <button type="submit" disabled={enviando}>{enviando ? 'Salvando…' : 'Salvar carro'}</button>
                <button type="button" className="ghost" onClick={onCancel} disabled={enviando}>Cancelar</button>
            </div>
        </form>
    )
}
