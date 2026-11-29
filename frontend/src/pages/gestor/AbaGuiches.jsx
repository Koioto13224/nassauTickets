import { useState } from 'react'
import Alerta from '../../components/Alerta'
import { usePolling } from '../../hooks/usePolling'
import { api } from '../../services/api'

/** Cadastro dos guichês de atendimento. */
export default function AbaGuiches() {
  const { dados: guiches, erro: erroLista, recarregar } = usePolling(() => api.guiches(false), 30000)
  const [form, setForm] = useState({ numero: '', descricao: '' })
  const [mensagem, setMensagem] = useState(null)

  async function criar(evento) {
    evento.preventDefault()
    try {
      const novo = await api.criarGuiche({ numero: Number(form.numero), descricao: form.descricao || null })
      setMensagem({ tipo: 'sucesso', texto: `Guichê ${novo.numero} criado.` })
      setForm({ numero: '', descricao: '' })
      recarregar()
    } catch (e) {
      setMensagem({ tipo: 'erro', texto: e.message })
    }
  }

  async function alternarAtivo(g) {
    try {
      await api.atualizarGuiche(g.id, { numero: g.numero, descricao: g.descricao, ativo: !g.ativo })
      setMensagem({ tipo: 'sucesso', texto: `Guichê ${g.numero} ${g.ativo ? 'desativado' : 'reativado'}.` })
      recarregar()
    } catch (e) {
      setMensagem({ tipo: 'erro', texto: e.message })
    }
  }

  return (
    <section className="cadastro">
      <form className="cartao formulario" onSubmit={criar}>
        <h2>Novo guichê</h2>
        <label>
          Número
          <input
            type="number" min="1" max="999" required value={form.numero}
            onChange={(e) => setForm({ ...form, numero: e.target.value })}
          />
        </label>
        <label>
          Descrição <small>(opcional)</small>
          <input value={form.descricao} maxLength={80} onChange={(e) => setForm({ ...form, descricao: e.target.value })} />
        </label>
        <button type="submit" className="botao botao-primario">Cadastrar</button>
      </form>

      <div className="cartao">
        <h2>Guichês</h2>
        <Alerta tipo={mensagem?.tipo} aoFechar={() => setMensagem(null)}>{mensagem?.texto}</Alerta>
        {erroLista && <Alerta>{erroLista.message}</Alerta>}
        <table className="tabela">
          <thead>
            <tr><th scope="col">Número</th><th scope="col">Descrição</th><th scope="col">Situação</th><th scope="col"><span className="sr-only">Ações</span></th></tr>
          </thead>
          <tbody>
            {guiches?.map((g) => (
              <tr key={g.id} className={g.ativo ? '' : 'inativo'}>
                <td>{g.numero}</td>
                <td>{g.descricao}</td>
                <td>{g.ativo ? 'Ativo' : 'Inativo'}</td>
                <td>
                  <button type="button" className="botao botao-fantasma botao-pequeno" onClick={() => alternarAtivo(g)}>
                    {g.ativo ? 'Desativar' : 'Reativar'}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  )
}
