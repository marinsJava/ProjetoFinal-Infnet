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
            <dl>
                <div><dt>E-mail</dt><dd>{usuario.email}</dd></div>
                <div>
                    <dt>Perfil de acesso</dt>
                    <dd>{usuario.role === 'ADMIN' ? 'ADMIN: consulta, cria, edita e exclui' : 'USER: somente consulta'}</dd>
                </div>
            </dl>
            <div className="actions">
                <button className="ghost" onClick={onBack}>Voltar ao catálogo</button>
            </div>
        </article>
    )
}
