import { useCallback, useEffect, useState } from 'react'
import {
  atualizarCarro, buscarCarro, buscarCarros, criarCarro, excluirCarro, listarCarros,
} from './services/api'
import SearchBar from './components/SearchBar'
import CarTable from './components/CarTable'
import CarForm from './components/CarForm.jsx'
import Pagination from './components/Pagination'

const PAGE_SIZE = 10

export default function App() {
  const [carros, setCarros] = useState([])
  const [total, setTotal] = useState(0)
  const [page, setPage] = useState(0)
  const [filtros, setFiltros] = useState(null) // null = listagem paginada
  const [formulario, setFormulario] = useState(null) // null | 'novo' | carro em edição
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

  const salvar = async (dados) => {
    if (formulario === 'novo') {
      await criarCarro(dados)
      setAviso('Carro cadastrado com sucesso.')
    } else {
      await atualizarCarro(formulario.id, dados)
      setAviso('Carro atualizado com sucesso.')
    }
    setFormulario(null)
    await carregar()
  }

  const editar = async (carro) => {
    setAviso(null)
    try {
      setFormulario(await buscarCarro(carro.id))
    } catch (falha) {
      setErro(falha.message)
      await carregar()
    }
  }

  const excluir = async (carro) => {
    if (!window.confirm(`Excluir o ${carro.fabricante} ${carro.modelo}?`)) return
    setAviso(null)
    try {
      await excluirCarro(carro.id)
      setAviso('Carro excluído.')
      if (carros.length === 1 && page > 0) setPage(page - 1)
      else await carregar()
    } catch (falha) {
      setErro(falha.message)
    }
  }

  return (
      <>
        <header className="topbar">
          <h1>ACME Carros</h1>
          <p>Catálogo conectado à API Spring Boot</p>
        </header>

        <main>
          {formulario ? (
              <CarForm
                  key={formulario === 'novo' ? 'novo' : formulario.id}
                  carro={formulario === 'novo' ? null : formulario}
                  onSubmit={salvar}
                  onCancel={() => setFormulario(null)}
              />
          ) : (
              <>
                <SearchBar
                    onSearch={(f) => { setFiltros(f); setPage(0) }}
                    onClear={() => { setFiltros(null); setPage(0) }}
                />

                <div className="toolbar">
                  <p className="count" aria-live="polite">
                    {carregando ? 'Carregando…' : `${total} carro(s)${filtros ? ' encontrados na busca' : ' no catálogo'}`}
                  </p>
                  <button onClick={() => { setAviso(null); setFormulario('novo') }}>Novo carro</button>
                </div>

                {aviso && <p className="success" role="status">{aviso}</p>}
                {erro && (
                    <div className="error" role="alert">
                      <span>{erro}</span>
                      <button className="ghost small" onClick={carregar}>Tentar novamente</button>
                    </div>
                )}
                {!erro && !carregando && <CarTable carros={carros} onEdit={editar} onDelete={excluir} />}
                {!erro && !filtros && (
                    <Pagination page={page} size={PAGE_SIZE} total={total} onChange={setPage} />
                )}
              </>
          )}
        </main>
      </>
  )
}
