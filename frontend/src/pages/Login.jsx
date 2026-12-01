import { useState } from 'react'
import Alerta from '../components/Alerta'
import Logo from '../components/Logo'
import { useAuth } from '../contexts/auth'
import { navegar } from '../hooks/useRota'

const PERFIS = [
  { id: 'ATENDENTE', titulo: 'Atendente', descricao: 'Chamar e atender senhas no guichê', destino: '/guiche' },
  { id: 'GESTOR', titulo: 'Gestor', descricao: 'Relatórios, usuários e guichês', destino: '/gestor' },
]

/** Login: primeiro escolhe-se o perfil (atendente ou gestor), depois informa-se login e senha. */
export default function Login({ perfilInicial = 'ATENDENTE' }) {
  const { login, logout, aviso } = useAuth()
  const [perfil, setPerfil] = useState(perfilInicial)
  const [form, setForm] = useState({ login: '', senha: '' })
  const [erro, setErro] = useState(null)
  const [enviando, setEnviando] = useState(false)

  const escolhido = PERFIS.find((p) => p.id === perfil)

  function alterar(evento) {
    setForm({ ...form, [evento.target.name]: evento.target.value })
  }

  async function enviar(evento) {
    evento.preventDefault()
    setEnviando(true)
    setErro(null)
    try {
      const usuario = await login(form.login, form.senha)
      // O gestor também pode entrar como atendente; o atendente não pode entrar como gestor
      if (perfil === 'GESTOR' && usuario.perfil !== 'GESTOR') {
        logout()
        setErro('Este usuário não tem perfil de gestor. Entre como atendente.')
        return
      }
      navegar(escolhido.destino)
    } catch (e) {
      setErro(e.message)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <main className="pagina pagina-centro">
      <form className="cartao formulario-login" onSubmit={enviar}>
        <div className="login-marca"><Logo tamanho={44} /></div>
        <h1>Entrar</h1>
        <Alerta tipo="aviso">{aviso}</Alerta>

        <fieldset className="escolha-perfil">
          <legend>Entrar como</legend>
          {PERFIS.map((p) => (
            <label key={p.id} className={`opcao-perfil ${perfil === p.id ? 'selecionada' : ''}`}>
              <input
                type="radio"
                name="perfil"
                value={p.id}
                checked={perfil === p.id}
                onChange={() => setPerfil(p.id)}
              />
              <span className="opcao-titulo">{p.titulo}</span>
              <span className="opcao-descricao">{p.descricao}</span>
            </label>
          ))}
        </fieldset>

        <Alerta aoFechar={() => setErro(null)}>{erro}</Alerta>
        <label>
          Login
          <input name="login" value={form.login} onChange={alterar} autoComplete="username" required />
        </label>
        <label>
          Senha
          <input name="senha" type="password" value={form.senha} onChange={alterar} autoComplete="current-password" required />
        </label>
        <button type="submit" className="botao botao-primario" disabled={enviando}>
          {enviando ? 'Entrando...' : `Entrar como ${escolhido.titulo.toLowerCase()}`}
        </button>
        <a href="#/" className="link-voltar">← Voltar à tela principal</a>
      </form>
    </main>
  )
}
