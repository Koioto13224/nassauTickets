import { useEffect, useRef, useState } from 'react'
import BadgeTipo from '../components/BadgeTipo'
import { usePolling } from '../hooks/usePolling'
import { useRelogio } from '../hooks/useRelogio'
import { api } from '../services/api'
import { anunciar, audioDisponivel } from '../services/audio'
import { gravarStorage, hora, lerStorage, TIPOS } from '../utils/formatar'

const CHAVE_CACHE = 'nassauTickets.painel'

/** Identifica uma chamada: muda quando há nova chamada ou "chamar novamente". */
const chaveChamada = (c) => (c ? `${c.codigo}|${c.chamadaEm}` : null)

/**
 * Painel da sala de espera: mostra as 5 últimas senhas chamadas (nunca a próxima).
 * Se o backend cair, continua exibindo as últimas chamadas conhecidas.
 */
export default function Painel() {
  const agora = useRelogio()
  const [somAtivo, setSomAtivo] = useState(false)
  const [destaque, setDestaque] = useState(false)
  const ultimaAnunciada = useRef(undefined)

  const { dados, erro } = usePolling(async () => {
    const painel = await api.painel()
    gravarStorage(CHAVE_CACHE, painel)
    return painel
  }, 2000)

  const painel = dados ?? lerStorage(CHAVE_CACHE, null)
  const atual = painel?.atual ?? null
  const anteriores = painel?.ultimasChamadas?.slice(1) ?? []
  const chave = chaveChamada(dados?.atual)

  // Anuncia (áudio + destaque visual) cada nova chamada
  useEffect(() => {
    if (!dados) return
    if (ultimaAnunciada.current === undefined) {
      ultimaAnunciada.current = chave // primeira carga: não anuncia
      return
    }
    if (chave && chave !== ultimaAnunciada.current) {
      ultimaAnunciada.current = chave
      if (somAtivo) anunciar(dados.atual.mensagemAudio)
      setDestaque(true)
      const id = setTimeout(() => setDestaque(false), 6000)
      return () => clearTimeout(id)
    }
  }, [chave, dados, somAtivo])

  function alternarSom() {
    const ativar = !somAtivo
    setSomAtivo(ativar)
    // O navegador só libera áudio depois de uma interação do usuário
    if (ativar && atual) anunciar(atual.mensagemAudio)
  }

  return (
    <main className="painel">
      <header className="painel-topo">
        <h1>Painel de chamadas</h1>
        <div className="painel-controles">
          {audioDisponivel() && (
            <button type="button" className="botao botao-claro" onClick={alternarSom} aria-pressed={somAtivo}>
              {somAtivo ? '🔊 Som ativado' : '🔇 Ativar som'}
            </button>
          )}
          <time className="painel-relogio" dateTime={agora.toISOString()}>
            {agora.toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' })}
          </time>
        </div>
      </header>

      {erro && (
        <div className="painel-offline" role="status">
          Sem conexão com o servidor — exibindo as últimas chamadas conhecidas.
        </div>
      )}

      <section className={`painel-atual ${destaque ? 'piscar' : ''}`} aria-live="assertive" aria-atomic="true">
        {atual ? (
          <>
            {atual.ultimaChamada && <p className="painel-ultima">Última chamada</p>}
            <p className="painel-rotulo">Senha</p>
            <p className={`painel-numero ${TIPOS[atual.tipo].classe}`}>{atual.numeroCurto}</p>
            <p className="painel-tipo">{atual.tipoDescricao}</p>
            <p className="painel-guiche">
              Guichê <strong>{atual.guiche}</strong>
            </p>
          </>
        ) : (
          <p className="painel-vazio">Aguardando a primeira chamada do dia</p>
        )}
      </section>

      <section className="painel-historico" aria-label="Chamadas anteriores">
        <h2>Últimas chamadas</h2>
        {anteriores.length === 0 ? (
          <p className="painel-vazio-pequeno">Nenhuma chamada anterior.</p>
        ) : (
          <ol>
            {anteriores.map((c) => (
              <li key={chaveChamada(c)}>
                <BadgeTipo tipo={c.tipo} />
                <span className="historico-numero">{c.numeroCurto}</span>
                <span className="historico-guiche">Guichê {c.guiche}</span>
                <span className="historico-hora">{hora(c.chamadaEm)}</span>
              </li>
            ))}
          </ol>
        )}
      </section>
    </main>
  )
}
