import { useState } from 'react'
import { atualizarCarro, buscarCarro, criarCarro, excluirCarro } from './services/api'
import { ehRegistroDesatualizado } from './services/erros'
import { useCarros } from './hooks/useCarros'
import SearchBar from './components/SearchBar'
import CarTable from './components/CarTable'
import CarForm from './components/CarForm'
import CarDetail from './components/CarDetail'
import ConfirmDialog from './components/ConfirmDialog'
import Pagination from './components/Pagination'

const PAGE_SIZE = 10

export default function Catalogo({ podeEditar }) {
    const lista = useCarros(PAGE_SIZE)
    const [formulario, setFormulario] = useState(null)
    const [visualizando, setVisualizando] = useState(null)
    const [destaqueId, setDestaqueId] = useState(null)
    const [paraExcluir, setParaExcluir] = useState(null)
    const [excluindo, setExcluindo] = useState(false)
    const [aviso, setAviso] = useState(null)

    const tratarDesatualizado = async (falha) => {
        setFormulario(null)
        setVisualizando(null)
        await lista.recarregar()
        lista.setErro(`${falha.message} A lista foi atualizada.`)
    }

    const salvar = async (dados) => {
        if (formulario === 'novo') {
            const criado = await criarCarro(dados)
            setDestaqueId(criado.id)
            setAviso(`Carro "${criado.modelo}" cadastrado com sucesso (id ${criado.id}).`)
            setFormulario(null)
            await lista.irParaInicio()
            return
        }
        try {
            await atualizarCarro(formulario.id, dados)
        } catch (falha) {
            if (ehRegistroDesatualizado(falha)) return tratarDesatualizado(falha)
            throw falha
        }
        setDestaqueId(formulario.id)
        setAviso('Carro atualizado com sucesso.')
        setFormulario(null)
        setVisualizando(null)
        await lista.recarregar()
    }

    const abrir = async (carro, destino) => {
        setAviso(null)
        try {
            const atual = await buscarCarro(carro.id)
            if (destino === 'detalhes') setVisualizando(atual)
            else setFormulario(atual)
        } catch (falha) {
            if (ehRegistroDesatualizado(falha)) return tratarDesatualizado(falha)
            lista.setErro(falha.message)
        }
    }

    const confirmarExclusao = async () => {
        const carro = paraExcluir
        setExcluindo(true)
        setAviso(null)
        try {
            await excluirCarro(carro.id)
            setAviso(`Carro "${carro.modelo}" excluído.`)
            await lista.aposExcluir()
        } catch (falha) {
            if (ehRegistroDesatualizado(falha)) {
                setAviso('Esse carro já havia sido removido. A lista foi atualizada.')
                await lista.recarregar()
            } else {
                lista.setErro(falha.message)
            }
        } finally {
            setExcluindo(false)
            setParaExcluir(null)
        }
    }

    const mudarPagina = (nova) => { setDestaqueId(null); lista.irParaPagina(nova) }
    const novoCarro = () => { setAviso(null); setFormulario('novo') }

    const conteudo = formulario ? (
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
            onEdit={podeEditar ? (carro) => { setVisualizando(null); setFormulario(carro) } : undefined}
        />
    ) : (
        <>
            <SearchBar
                key={lista.chaveBusca}
                onSearch={(filtros) => { setDestaqueId(null); lista.buscar(filtros) }}
                onClear={lista.limparBusca}
            />

            <div className="toolbar">
                <p className="count" aria-live="polite">
                    {lista.carregando
                        ? 'Carregando…'
                        : `${lista.total} carro(s)${lista.filtros ? ' encontrados na busca' : ' no catálogo · mais recentes primeiro'}`}
                </p>
                {podeEditar && <button onClick={novoCarro}>Novo carro</button>}
            </div>

            {aviso && <p className="success" role="status">{aviso}</p>}
            {lista.erro && (
                <div className="error" role="alert">
                    <span>{lista.erro}</span>
                    <button className="ghost small" onClick={lista.recarregar}>Tentar novamente</button>
                </div>
            )}
            {!lista.erro && !lista.carregando && (
                <CarTable
                    carros={lista.carros}
                    destaqueId={destaqueId}
                    podeEditar={podeEditar}
                    onView={(carro) => abrir(carro, 'detalhes')}
                    onEdit={(carro) => abrir(carro, 'editar')}
                    onDelete={setParaExcluir}
                />
            )}
            {!lista.erro && !lista.filtros && (
                <Pagination page={lista.pagina} size={lista.tamanhoPagina} total={lista.total} onChange={mudarPagina} />
            )}
        </>
    )

    return (
        <>
            <main>{conteudo}</main>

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
