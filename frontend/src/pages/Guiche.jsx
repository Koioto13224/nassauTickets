import { useState } from 'react'
import Alerta from '../components/Alerta'
import BadgeTipo from '../components/BadgeTipo'
import ResumoFila from '../components/ResumoFila'
import { usePolling } from '../hooks/usePolling'
import { useRelogio } from '../hooks/useRelogio'
import { api } from '../services/api'
import { duracaoDesde, gravarStorage, hora, lerStorage, STATUS, TIPOS } from '../utils/formatar'

const CHAVE_GUICHE = 'nassauTickets.guiche'

/** Tela do Agente Atendente no guichê. */
export default function Guiche() {
  const [guicheId, setGuicheId] = useState(() => lerStorage(CHAVE_GUICHE, null))
  const [mensagem, setMensagem] = useState(null)
  const [ocupado, setOcupado] = useState(false)
  const agora = useRelogio()

  const guiches = usePolling(() => api.guiches(true), 60000)
  const atual = usePolling(() => (guicheId ? api.senhaAtual(guicheId) : null), 3000, guicheId)
  const fila = usePolling(api.fila, 3000)

  const senha = atual.dados
  const guicheSelecionado = guiches.dados?.find((g) => g.id === guicheId)

  function escolherGuiche(evento) {
    const id = evento.target.value ? Number(evento.target.value) : null
    setGuicheId(id)
    gravarStorage(CHAVE_GUICHE, id)
    setMensagem(null)
  }

  /** Executa uma ação do atendimento e atualiza a tela. */
  async function executar(acao, textoSucesso) {
    setOcupado(true)
    setMensagem(null)
    try {
      const resultado = await acao()
      setMensagem({ tipo: 'sucesso', texto: textoSucesso(resultado) })
    } catch (e) {
      setMensagem({ tipo: e.status === 404 ? 'aviso' : 'erro', texto: e.message })
    } finally {
      setOcupado(false)
      atual.recarregar()
      fila.recarregar()
    }
  }

  const chamarProxima = () =>
    executar(() => api.chamarProxima(guicheId), (s) => `Senha ${s.numeroCurto} chamada no painel.`)
  const chamarNovamente = () =>
    executar(() => api.chamarNovamente(senha.id), (s) => `Última chamada da senha ${s.numeroCurto}.`)
  const iniciar = () => executar(() => api.iniciar(senha.id), (s) => `Atendimento da senha ${s.numeroCurto} iniciado.`)
  const finalizar = () =>
    executar(() => api.finalizar(senha.id), (s) => `Atendimento da senha ${s.numeroCurto} finalizado.`)
  const naoCompareceu = () =>
    executar(() => api.naoCompareceu(senha.id), (s) => `Senha ${s.numeroCurto} registrada como não compareceu.`)

  return (
    <main className="pagina">
      <div className="titulo-linha">
        <h1>Guichê {guicheSelecionado ? guicheSelecionado.numero : ''}</h1>
        <label className="seletor-guiche">
          Meu guichê
          <select value={guicheId ?? ''} onChange={escolherGuiche}>
            <option value="">Selecione...</option>
            {guiches.dados?.map((g) => (
              <option key={g.id} value={g.id}>
                {g.descricao ?? `Guichê ${g.numero}`}
              </option>
            ))}
          </select>
        </label>
      </div>

      {guiches.erro && <Alerta>{guiches.erro.message}</Alerta>}

      {!guicheId ? (
        <section className="cartao estado-vazio">
          <p>Selecione o guichê em que você está atendendo para começar.</p>
        </section>
      ) : (
        <div className="guiche-grade">
          <section className="cartao guiche-atendimento" aria-live="polite">
            <h2>Atendimento atual</h2>
            <Alerta tipo={mensagem?.tipo} aoFechar={() => setMensagem(null)}>{mensagem?.texto}</Alerta>

            {senha ? (
              <div className="senha-atual">
                <div className="senha-atual-topo">
                  <BadgeTipo tipo={senha.tipo} completo />
                  <span className={`status status-${senha.status.toLowerCase()}`}>{STATUS[senha.status]}</span>
                </div>
                <p className={`senha-atual-numero ${TIPOS[senha.tipo].classe}`}>{senha.numeroCurto}</p>
                <p className="senha-atual-codigo">{senha.codigo}</p>
                <dl className="linha-tempo">
                  <div><dt>Emitida</dt><dd>{hora(senha.emitidaEm)}</dd></div>
                  <div><dt>1ª chamada</dt><dd>{hora(senha.primeiraChamadaEm)}</dd></div>
                  {senha.segundaChamadaEm && <div><dt>2ª chamada</dt><dd>{hora(senha.segundaChamadaEm)}</dd></div>}
                  {senha.inicioAtendimentoEm && (
                    <div>
                      <dt>Em atendimento há</dt>
                      <dd className="cronometro">{duracaoDesde(senha.inicioAtendimentoEm, agora.getTime())}</dd>
                    </div>
                  )}
                </dl>

                <div className="acoes">
                  {senha.status === 'CHAMADA' && (
                    <>
                      <button type="button" className="botao botao-primario" onClick={iniciar} disabled={ocupado}>
                        Iniciar atendimento
                      </button>
                      <button type="button" className="botao botao-secundario" onClick={chamarNovamente} disabled={ocupado}>
                        Chamar novamente
                      </button>
                    </>
                  )}
                  {senha.status === 'CHAMADA_NOVAMENTE' && (
                    <>
                      <button type="button" className="botao botao-primario" onClick={iniciar} disabled={ocupado}>
                        Iniciar atendimento
                      </button>
                      <button type="button" className="botao botao-perigo" onClick={naoCompareceu} disabled={ocupado}>
                        Não compareceu
                      </button>
                    </>
                  )}
                  {senha.status === 'EM_ATENDIMENTO' && (
                    <button type="button" className="botao botao-primario" onClick={finalizar} disabled={ocupado}>
                      Finalizar atendimento
                    </button>
                  )}
                </div>
              </div>
            ) : atual.erro ? (
              <div className="guiche-livre">
                <p>Não foi possível consultar o atendimento deste guichê. Tentando novamente...</p>
              </div>
            ) : (
              <div className="guiche-livre">
                <p>Guichê livre.</p>
                <button
                  type="button"
                  className="botao botao-primario botao-grande"
                  onClick={chamarProxima}
                  disabled={ocupado}
                >
                  Chamar próxima senha
                </button>
              </div>
            )}
          </section>

          <aside className="cartao guiche-fila">
            <h2>Fila de espera</h2>
            <ResumoFila fila={fila.dados} />
            <p className="dica">
              Ordem de chamada: SP → SE/SG → SP → SE/SG. Depois de duas chamadas sem comparecimento,
              a senha é considerada abandonada.
            </p>
          </aside>
        </div>
      )}
    </main>
  )
}
