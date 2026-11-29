import { useState } from 'react'
import Alerta from '../components/Alerta'
import BadgeTipo from '../components/BadgeTipo'
import Comprovante from '../components/Comprovante'
import EscolhaTipoSenha from '../components/EscolhaTipoSenha'
import { useEmissaoSenha } from '../hooks/useEmissaoSenha'
import { usePolling } from '../hooks/usePolling'
import { api } from '../services/api'
import { hora, TIPOS } from '../utils/formatar'

/**
 * Tela principal: botão "Emitir senha", a próxima senha a ser chamada
 * e, abaixo, as próximas senhas que ainda aguardam chamada.
 */
export default function Inicio() {
  const [escolhendo, setEscolhendo] = useState(false)
  const previsao = usePolling(() => api.proximas(10), 3000)
  const emissao = useEmissaoSenha(() => {
    setEscolhendo(false)
    previsao.recarregar()
  })

  const dados = previsao.dados
  const proxima = dados?.proxima ?? null
  const proximas = dados?.proximas ?? []

  return (
    <main className="pagina tela-principal">
      {/* ---------- Emitir senha ---------- */}
      <section className="principal-emitir" aria-label="Emissão de senha">
        {emissao.senha ? (
          <Comprovante senha={emissao.senha} aoConcluir={emissao.limpar} />
        ) : escolhendo ? (
          <div className="cartao principal-escolha">
            <div className="principal-escolha-topo">
              <h1>Escolha o tipo de atendimento</h1>
              <button type="button" className="botao botao-fantasma" onClick={() => setEscolhendo(false)}>
                Cancelar
              </button>
            </div>
            <Alerta aoFechar={emissao.limparErro}>{emissao.erro}</Alerta>
            <EscolhaTipoSenha aoEscolher={emissao.emitir} desabilitado={emissao.emitindo} compacto />
            <p className="dica">Nenhum dado pessoal é solicitado. A senha é anônima.</p>
          </div>
        ) : (
          <button type="button" className="botao-emitir" onClick={() => setEscolhendo(true)}>
            Emitir senha
          </button>
        )}
      </section>

      {/* ---------- Próxima senha ---------- */}
      <section className="cartao principal-proxima" aria-labelledby="titulo-proxima" aria-live="polite">
        <h2 id="titulo-proxima">Próxima senha</h2>
        {previsao.erro && !dados ? (
          <Alerta>{previsao.erro.message}</Alerta>
        ) : previsao.carregando && !dados ? (
          <p className="dica">Carregando...</p>
        ) : proxima ? (
          <div className="proxima-conteudo">
            <span className={`proxima-numero ${TIPOS[proxima.tipo].classe}`}>{proxima.numeroCurto}</span>
            <div className="proxima-info">
              <BadgeTipo tipo={proxima.tipo} completo />
              <span className="dica">Emitida às {hora(proxima.emitidaEm)}</span>
            </div>
          </div>
        ) : (
          <p className="principal-vazio">Nenhuma senha aguardando chamada.</p>
        )}
      </section>

      {/* ---------- Próximas senhas ---------- */}
      <section className="cartao principal-proximas" aria-labelledby="titulo-proximas">
        <h2 id="titulo-proximas">
          Próximas senhas
          {dados && <small> ({dados.totalAguardando} aguardando)</small>}
        </h2>
        {proximas.length === 0 ? (
          <p className="dica">Nenhuma outra senha na fila.</p>
        ) : (
          <ol className="lista-proximas">
            {proximas.map((s) => (
              <li key={s.codigo}>
                <span className="lista-posicao">{s.posicao}º</span>
                <span className="lista-numero">{s.numeroCurto}</span>
                <BadgeTipo tipo={s.tipo} />
                <span className="lista-hora">{hora(s.emitidaEm)}</span>
              </li>
            ))}
          </ol>
        )}
        {dados && dados.totalAguardando > proximas.length + (proxima ? 1 : 0) && (
          <p className="dica">E mais {dados.totalAguardando - proximas.length - 1} senha(s) na fila.</p>
        )}
        <p className="dica nota-previsao">
          Ordem prevista pela regra de prioridade (SP → SE/SG → SP...). Uma nova senha prioritária pode alterar a ordem.
        </p>
      </section>
    </main>
  )
}
