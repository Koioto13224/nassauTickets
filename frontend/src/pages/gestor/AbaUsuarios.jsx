import { useState } from 'react'
import Alerta from '../../components/Alerta'
import { useAuth } from '../../contexts/auth'
import { usePolling } from '../../hooks/usePolling'
import { api } from '../../services/api'

const VAZIO = { nome: '', login: '', senha: '', perfil: 'ATENDENTE' }

/** Cadastro de atendentes e gestores. */
export default function AbaUsuarios() {
  const { usuario: logado } = useAuth()
  const { dados: usuarios, erro: erroLista, recarregar } = usePolling(api.usuarios, 30000)
  const [form, setForm] = useState(VAZIO)
  const [mensagem, setMensagem] = useState(null)

  function alterar(evento) {
    setForm({ ...form, [evento.target.name]: evento.target.value })
  }

  async function criar(evento) {
    evento.preventDefault()
    try {
      const novo = await api.criarUsuario(form)
      setMensagem({ tipo: 'sucesso', texto: `Usuário ${novo.login} criado.` })
      setForm(VAZIO)
      recarregar()
    } catch (e) {
      const campos = e.campos ? ` (${Object.entries(e.campos).map(([c, m]) => `${c}: ${m}`).join('; ')})` : ''
      setMensagem({ tipo: 'erro', texto: e.message + campos })
    }
  }

  async function alternarAtivo(u) {
    try {
      await api.atualizarUsuario(u.id, { nome: u.nome, perfil: u.perfil, ativo: !u.ativo })
      setMensagem({ tipo: 'sucesso', texto: `Usuário ${u.login} ${u.ativo ? 'desativado' : 'reativado'}.` })
      recarregar()
    } catch (e) {
      setMensagem({ tipo: 'erro', texto: e.message })
    }
  }

  return (
    <section className="cadastro">
      <form className="cartao formulario" onSubmit={criar}>
        <h2>Novo usuário</h2>
        <label>
          Nome
          <input name="nome" value={form.nome} onChange={alterar} required maxLength={120} />
        </label>
        <label>
          Login
          <input name="login" value={form.login} onChange={alterar} required minLength={3} maxLength={60} autoComplete="off" />
        </label>
        <label>
          Senha
          <input name="senha" type="password" value={form.senha} onChange={alterar} required minLength={6} autoComplete="new-password" />
        </label>
        <label>
          Perfil
          <select name="perfil" value={form.perfil} onChange={alterar}>
            <option value="ATENDENTE">Atendente</option>
            <option value="GESTOR">Gestor (atendente + cadastros e relatórios)</option>
          </select>
        </label>
        <button type="submit" className="botao botao-primario">Cadastrar</button>
      </form>

      <div className="cartao">
        <h2>Usuários</h2>
        <Alerta tipo={mensagem?.tipo} aoFechar={() => setMensagem(null)}>{mensagem?.texto}</Alerta>
        {erroLista && <Alerta>{erroLista.message}</Alerta>}
        <div className="tabela-rolagem">
          <table className="tabela">
            <thead>
              <tr><th scope="col">Nome</th><th scope="col">Login</th><th scope="col">Perfil</th><th scope="col">Situação</th><th scope="col"><span className="sr-only">Ações</span></th></tr>
            </thead>
            <tbody>
              {usuarios?.map((u) => (
                <tr key={u.id} className={u.ativo ? '' : 'inativo'}>
                  <td>{u.nome}</td>
                  <td>{u.login}</td>
                  <td>{u.perfil === 'GESTOR' ? 'Gestor' : 'Atendente'}</td>
                  <td>{u.ativo ? 'Ativo' : 'Inativo'}</td>
                  <td>
                    {u.id !== logado.id && (
                      <button type="button" className="botao botao-fantasma botao-pequeno" onClick={() => alternarAtivo(u)}>
                        {u.ativo ? 'Desativar' : 'Reativar'}
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </section>
  )
}
