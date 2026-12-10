import DefinitionList from './DefinitionList'

const DESCRICAO_PERFIL = {
    ADMIN: 'ADMIN: consulta, cria, edita e exclui',
    USER: 'USER: somente consulta',
}

export default function Profile({ usuario, onBack }) {
    return (
        <article className="car-detail">
            <h2>Meu perfil</h2>
            <div className="profile-head">
                {usuario.avatar && (
                    <img src={usuario.avatar} alt="" width="72" height="72" referrerPolicy="no-referrer" />
                )}
                <div>
                    <p className="strong">{usuario.nome}</p>
                    <p className="muted">{usuario.cargo}</p>
                </div>
            </div>
            <DefinitionList
                itens={[
                    ['E-mail', usuario.email],
                    ['Perfil de acesso', DESCRICAO_PERFIL[usuario.role] ?? usuario.role],
                ]}
            />
            <div className="actions">
                <button className="ghost" onClick={onBack}>Voltar ao catálogo</button>
            </div>
        </article>
    )
}
