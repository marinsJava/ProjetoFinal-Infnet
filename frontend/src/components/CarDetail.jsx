import DefinitionList from './DefinitionList'

export default function CarDetail({ carro, onBack, onEdit }) {
    return (
        <article className="car-detail">
            <h2>{carro.modelo}</h2>
            <DefinitionList
                itens={[
                    ['Fabricante', carro.fabricante],
                    ['País', carro.pais],
                    ['Ano', carro.ano],
                    ['Cor', carro.cor],
                    ['Potência', `${carro.cavalosDePotencia} cv`],
                    ['Código (id)', carro.id],
                ]}
            />
            <div className="actions">
                <button className="ghost" onClick={onBack}>Voltar à lista</button>
                {onEdit && <button onClick={() => onEdit(carro)}>Editar</button>}
            </div>
        </article>
    )
}
