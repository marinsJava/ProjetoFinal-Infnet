import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { validarLogin } from '../services/validation'

export default function LoginForm() {
    const { entrar, aviso } = useAuth()
    const [valores, setValores] = useState({ email: '', senha: '' })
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
        const encontrados = validarLogin(valores)
        if (Object.keys(encontrados).length > 0) return setErros(encontrados)

        setEnviando(true)
        try {
            await entrar(valores.email.trim(), valores.senha)
        } catch (falha) {
            setErroGeral(falha.message)
            setValores((atual) => ({ ...atual, senha: '' }))
        } finally {
            setEnviando(false)
        }
    }

    return (
        <form className="car-form login" onSubmit={enviar} noValidate>
            <h2>Entrar na sua conta</h2>

            {aviso && <p className="success" role="status">{aviso}</p>}

            <div className="form-grid single">
                <label>
                    E-mail
                    <input
                        type="email"
                        autoComplete="username"
                        value={valores.email}
                        onChange={atualizar('email')}
                        aria-invalid={erros.email ? 'true' : 'false'}
                    />
                    {erros.email && <span className="field-error">{erros.email}</span>}
                </label>
                <label>
                    Senha
                    <input
                        type="password"
                        autoComplete="current-password"
                        value={valores.senha}
                        onChange={atualizar('senha')}
                        aria-invalid={erros.senha ? 'true' : 'false'}
                    />
                    {erros.senha && <span className="field-error">{erros.senha}</span>}
                </label>
            </div>

            {erroGeral && <p className="error" role="alert">{erroGeral}</p>}

            <div className="actions">
                <button type="submit" disabled={enviando}>{enviando ? 'Entrando…' : 'Entrar'}</button>
            </div>

            <details className="dev-hint">
                <summary>Usuários de teste (apenas desenvolvimento)</summary>
                <p>Senha de todos: <code>senha123</code></p>
                <ul>
                    <li><code>wile@acme.com</code> · ADMIN (consulta, cria, edita e exclui)</li>
                    <li><code>bugs@acme.com</code> · ADMIN</li>
                    <li><code>roadrunner@acme.com</code> · USER (somente consulta)</li>
                </ul>
            </details>
        </form>
    )
}
