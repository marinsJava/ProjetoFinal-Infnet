export default function CarTable({ carros, destaqueId, podeEditar = false, onView, onEdit, onDelete }) {
  if (carros.length === 0) {
    return <p className="empty">Nenhum carro encontrado. Tente outro modelo, fabricante ou país.</p>
  }

  return (
      <div className="table-wrap">
        <table>
          <thead>
          <tr>
            <th>Modelo</th>
            <th>Fabricante</th>
            <th>País</th>
            <th>Ano</th>
            <th>Cor</th>
            <th className="num">Potência</th>
            <th><span className="sr-only">Ações</span></th>
          </tr>
          </thead>
          <tbody>
          {carros.map((carro) => (
              <tr key={carro.id} className={carro.id === destaqueId ? 'destaque' : undefined}>
                <td className="strong">{carro.modelo}</td>
                <td>{carro.fabricante}</td>
                <td>{carro.pais}</td>
                <td>{carro.ano}</td>
                <td>{carro.cor}</td>
                <td className="num">{carro.cavalosDePotencia} cv</td>
                <td className="row-actions">
                  <button className="ghost small" onClick={() => onView(carro)}>Detalhes</button>
                  {podeEditar && (
                      <>
                        <button className="ghost small" onClick={() => onEdit(carro)}>Editar</button>
                        <button className="danger small" onClick={() => onDelete(carro)}>Excluir</button>
                      </>
                  )}
                </td>
              </tr>
          ))}
          </tbody>
        </table>
      </div>
  )
}
