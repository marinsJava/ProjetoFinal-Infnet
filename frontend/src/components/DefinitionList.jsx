export default function DefinitionList({ itens }) {
    return (
        <dl>
            {itens.map(([rotulo, valor]) => (
                <div key={rotulo}>
                    <dt>{rotulo}</dt>
                    <dd>{valor}</dd>
                </div>
            ))}
        </dl>
    )
}
