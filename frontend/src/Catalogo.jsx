import { useCallback, useEffect, useState } from 'react'
import {
    atualizarCarro, buscarCarro, buscarCarros, criarCarro, excluirCarro, listarCarros,
} from './services/api'
import SearchBar from './components/SearchBar'
import CarTable from './components/CarTable'
import CarForm from './components/CarForm'
import CarDetail from './components/CarDetail'
import ConfirmDialog from './components/ConfirmDialog'
import Pagination from './components/Pagination'

const PAGE_SIZE = 10

export default function Catalogo({ podeEditar }) {
    const [carros, setCarros] = useState([])
    const [total, setTotal] = useState(0)
    const [page, setPage] = useState(0)
    const [filtros, setFiltros] = useState(null)
    const [formulario, setFormulario] = useState(null)
    const [visualizando, setVisualizando] = useState(null)
    const [destaqueId, setDestaqueId] = useState(null)
    const [buscaKey, setBuscaKey] = useState(0)
    const [paraExcluir, setParaExcluir] = useState(null)
    const [excluindo, setExcluindo] = useState(false)
    const [carregando, setCarregando] = useState(true)
    const [erro, setErro] = useState(null)
    const [aviso, setAviso] = useState(null)

    const carregar = useCallback(async () => {
        setCarregando(true)
        setErro(null)
        try {
            if (filtros) {
                const resultado = await buscarCarros(filtros)
                setCarros(resultado)
                setTotal(resultado.length)
            } else {
                const resultado = await listarCarros({ page, size: PAGE_SIZE })
                setCarros(resultado.carros)
                setTotal(resultado.total)
            }
        } catch (falha) {
            setErro(falha.message)
        } finally {
            setCarregando(false)
        }
    }, [page, filtros])

    useEffect(() => { carregar() }, [carregar])

    const irParaInicio = async () => {
        if (filtros !== null || page !== 0) {
            setFiltros(null)
            setPage(0)
            setBuscaKey((k) => k + 1)
        } else {
            await carregar()
        }
    }

    const salvar = async (dados) => {
        if (formulario === 'novo') {
            const criado = await criarCarro(dados)
            setDestaqueId(criado.id)
            setAviso(`Carro "${criado.modelo}" cadastrado com sucesso (id ${criado.id}).`)
            setFormulario(null)
            await irParaInicio()
        } else {
            try {
                await atualizarCarro(formulario.id, dados)
            } catch (falha) {
                if (falha.status === 404) {
                    setFormulario(null)
                    setVisualizando(null)
                    await carregar()
                    setErro(`${falha.message} A lista foi atualizada.`)
                    return
                }
                throw falha
            }
            setDestaqueId(formulario.id)
            setAviso('Carro atualizado com sucesso.')
            setFormulario(null)
            setVisualizando(null)
            await carregar()
        }
    }

    const abrir = async (carro, destino) => {
        setAviso(null)
        try {
            const atual = await buscarCarro(carro.id)
            if (destino === 'detalhes') setVisualizando(atual)
            else setFormulario(atual)
        } catch (falha) {
            setErro(falha.message)
            await carregar()
        }
    }

    const confirmarExclusao = async () => {
        const carro = paraExcluir
        setExcluindo(true)
        setAviso(null)
        try {
            await excluirCarro(carro.id)
            setAviso(`Carro "${carro.modelo}" excluído.`)
            if (carros.length === 1 && page > 0) setPage(page - 1)
            else await carregar()
        } catch (falha) {
            if (falha.status === 404) {
                setAviso('Esse carro já havia sido removido. A lista foi atualizada.')
                await carregar()
            } else {
                setErro(falha.message)
            }
        } finally {
            setExcluindo(false)
            setParaExcluir(null)
        }
    }

    const mudarPagina = (nova) => { setDestaqueId(null); setPage(nova) }

    return (
        <>
            <main>
                {formulario ? (
                    <CarForm
                        key={formulario === 'novo' ? 'novo' : formulario.id}
                        carro={formulario === 'novo' ? null : formulario}
                        onSubmit={salvar}
                        onCancel={() => setFormulario(null)}
                    />
                ) : visualizando ? (
                    <CarDetail
                        carro={visualizando}
                        onBack={() => setVisualizando(null)}
                        onEdit={(carro) => { setVisualizando(null); setFormulario(carro) }}
                    />
                ) : (
                    <>
                        <SearchBar
                            key={buscaKey}
                            onSearch={(f) => { setDestaqueId(null); setFiltros(f); setPage(0) }}
                            onClear={() => { setFiltros(null); setPage(0) }}
                        />

                        <div className="toolbar">
                            <p className="count" aria-live="polite">
                                {carregando
                                    ? 'Carregando…'
                                    : `${total} carro(s)${filtros ? ' encontrados na busca' : ' no catálogo · mais recentes primeiro'}`}
                            </p>
                            {podeEditar && (
                                <button onClick={() => { setAviso(null); setFormulario('novo') }}>Novo carro</button>
                            )}
                        </div>

                        {aviso && <p className="success" role="status">{aviso}</p>}
                        {erro && (
                            <div className="error" role="alert">
                                <span>{erro}</span>
                                <button className="ghost small" onClick={carregar}>Tentar novamente</button>
                            </div>
                        )}
                        {!erro && !carregando && (
                            <CarTable
                                carros={carros}
                                destaqueId={destaqueId}
                                podeEditar={podeEditar}
                                onView={(c) => abrir(c, 'detalhes')}
                                onEdit={(c) => abrir(c, 'editar')}
                                onDelete={setParaExcluir}
                            />
                        )}
                        {!erro && !filtros && (
                            <Pagination page={page} size={PAGE_SIZE} total={total} onChange={mudarPagina} />
                        )}
                    </>
                )}
            </main>

            {paraExcluir && (
                <ConfirmDialog
                    titulo="Excluir carro?"
                    mensagem={`${paraExcluir.fabricante} ${paraExcluir.modelo} (${paraExcluir.ano}) será removido. Essa ação não pode ser desfeita.`}
                    processando={excluindo}
                    onConfirm={confirmarExclusao}
                    onCancel={() => setParaExcluir(null)}
                />
            )}
        </>
    )
}
