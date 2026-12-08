export default function CarDetail({ carro, onBack, onEdit }) {
    const campos = [
        ['Fabricante', carro.fabricante],
        ['País', carro.pais],
        ['Ano', carro.ano],
        ['Cor', carro.cor],
        ['Potência', `${carro.cavalosDePotencia} cv`],
        ['Código (id)', carro.id],
    ]

    return (
        <article className="car-detail">
            <h2>{carro.modelo}</h2>
            <dl>
                {campos.map(([rotulo, valor]) => (
                    <div key={rotulo}>
                        <dt>{rotulo}</dt>
                        <dd>{valor}</dd>
                    </div>
                ))}
            </dl>
            <div className="actions">
                <button className="ghost" onClick={onBack}>Voltar à lista</button>
                <button onClick={() => onEdit(carro)}>Editar</button>
            </div>
        </article>
    )
}
