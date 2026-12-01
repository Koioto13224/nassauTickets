import { useState } from 'react'
import Alerta from '../../components/Alerta'
import ResumoFila from '../../components/ResumoFila'
import { usePolling } from '../../hooks/usePolling'
import { api } from '../../services/api'
import { dataHora } from '../../utils/formatar'

/** Situação do expediente, encerramento manual e simulação de dados. */
export default function AbaExpediente() {
  const expediente = usePolling(api.expediente, 15000)
  const fila = usePolling(api.fila, 5000)
  const [mensagem, setMensagem] = useState(null)
  const [simulacao, setSimulacao] = useState({ data: '', quantidade: 150 })
  const [simulando, setSimulando] = useState(false)

  async function encerrar() {
    if (!window.confirm('Encerrar o expediente? Todas as senhas que estão aguardando serão descartadas.')) return
    try {
      const r = await api.encerrarExpediente()
      setMensagem({ tipo: 'sucesso', texto: `Expediente encerrado. ${r.senhasDescartadas} senha(s) descartada(s).` })
      fila.recarregar()
    } catch (e) {
      setMensagem({ tipo: 'erro', texto: e.message })
    }
  }

  async function simular(evento) {
    evento.preventDefault()
    setSimulando(true)
    try {
      const r = await api.simular(simulacao.data, Number(simulacao.quantidade))
      setMensagem({
        tipo: 'sucesso',
        texto: `Simulação de ${new Date(`${r.data}T00:00`).toLocaleDateString('pt-BR')}: ${r.emitidas} emitidas, `
          + `${r.atendidas} atendidas, ${r.naoCompareceram} não compareceram, ${r.descartadas} descartadas.`,
      })
    } catch (e) {
      setMensagem({ tipo: 'erro', texto: e.message })
    } finally {
      setSimulando(false)
    }
  }

  const exp = expediente.dados

  return (
    <section className="cadastro">
      <div className="cartao">
        <h2>Expediente</h2>
        {exp && (
          <>
            <p className={`selo ${exp.aberto ? 'selo-aberto' : 'selo-fechado'}`}>
              {exp.aberto ? 'Aberto' : 'Fechado'}
            </p>
            <p>Horário: {exp.inicio.slice(0, 5)} às {exp.fim.slice(0, 5)} · Agora: {dataHora(exp.agora)}</p>
            {!exp.validacaoAtiva && (
              <p className="dica">A validação de horário está desligada (VALIDAR_EXPEDIENTE=false).</p>
            )}
          </>
        )}
        <h3>Fila agora</h3>
        <ResumoFila fila={fila.dados} />
        <button type="button" className="botao botao-perigo" onClick={encerrar}>
          Encerrar expediente agora
        </button>
        <p className="dica">O encerramento também acontece automaticamente às 17h.</p>
      </div>

      <form className="cartao formulario" onSubmit={simular}>
        <h2>Simular um dia</h2>
        <p className="dica">
          Gera um dia de atendimento fictício (com cerca de 5% de não comparecimento) para testar os relatórios.
          Só aceita datas anteriores a hoje.
        </p>
        <label>
          Data <small>(vazio = ontem)</small>
          <input type="date" value={simulacao.data} onChange={(e) => setSimulacao({ ...simulacao, data: e.target.value })} />
        </label>
        <label>
          Quantidade de senhas
          <input
            type="number" min="1" max="900" required value={simulacao.quantidade}
            onChange={(e) => setSimulacao({ ...simulacao, quantidade: e.target.value })}
          />
        </label>
        <button type="submit" className="botao botao-primario" disabled={simulando}>
          {simulando ? 'Simulando...' : 'Simular'}
        </button>
      </form>

      <div className="largura-total">
        <Alerta tipo={mensagem?.tipo} aoFechar={() => setMensagem(null)}>{mensagem?.texto}</Alerta>
      </div>
    </section>
  )
}
