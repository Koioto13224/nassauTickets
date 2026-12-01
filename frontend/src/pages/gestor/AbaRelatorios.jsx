import { useEffect, useState } from 'react'
import Alerta from '../../components/Alerta'
import BadgeTipo from '../../components/BadgeTipo'
import { api } from '../../services/api'
import { dataHora, hojeIso, minutos, STATUS, TIPOS } from '../../utils/formatar'

const POR_PAGINA = 50

/** Relatórios diário e mensal com resumo, detalhado e auditoria. */
export default function AbaRelatorios() {
  const [periodo, setPeriodo] = useState('diario')
  const [data, setData] = useState(hojeIso)
  const [mes, setMes] = useState(() => hojeIso().slice(0, 7))
  const [relatorio, setRelatorio] = useState(null)
  const [erro, setErro] = useState(null)
  const [carregando, setCarregando] = useState(false)
  const [consulta, setConsulta] = useState(0)

  useEffect(() => {
    let ativo = true
    const buscar = periodo === 'diario' ? api.relatorioDiario(data) : api.relatorioMensal(mes)
    buscar
      .then((r) => ativo && (setRelatorio(r), setErro(null)))
      .catch((e) => ativo && setErro(e.message))
      .finally(() => ativo && setCarregando(false))
    return () => {
      ativo = false
    }
    // a busca roda ao abrir a aba e a cada clique em "Gerar"
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [consulta])

  function gerar(evento) {
    evento.preventDefault()
    setCarregando(true)
    setConsulta((c) => c + 1)
  }

  return (
    <section>
      <form className="filtros cartao" onSubmit={gerar}>
        <fieldset className="grupo-radio">
          <legend>Período</legend>
          <label>
            <input type="radio" name="periodo" value="diario" checked={periodo === 'diario'} onChange={() => setPeriodo('diario')} />
            Diário
          </label>
          <label>
            <input type="radio" name="periodo" value="mensal" checked={periodo === 'mensal'} onChange={() => setPeriodo('mensal')} />
            Mensal
          </label>
        </fieldset>
        {periodo === 'diario' ? (
          <label>
            Data
            <input type="date" value={data} onChange={(e) => setData(e.target.value)} required />
          </label>
        ) : (
          <label>
            Mês
            <input type="month" value={mes} onChange={(e) => setMes(e.target.value)} required />
          </label>
        )}
        <button type="submit" className="botao botao-primario" disabled={carregando}>
          {carregando ? 'Gerando...' : 'Gerar relatório'}
        </button>
        {relatorio && (
          <button type="button" className="botao botao-fantasma" onClick={() => window.print()}>
            Imprimir
          </button>
        )}
      </form>

      <Alerta aoFechar={() => setErro(null)}>{erro}</Alerta>
      {relatorio && <Relatorio relatorio={relatorio} />}
    </section>
  )
}

function Relatorio({ relatorio }) {
  const { resumo } = relatorio
  const periodo = relatorio.inicio === relatorio.fim
    ? new Date(`${relatorio.inicio}T00:00`).toLocaleDateString('pt-BR')
    : `${new Date(`${relatorio.inicio}T00:00`).toLocaleDateString('pt-BR')} a ${new Date(`${relatorio.fim}T00:00`).toLocaleDateString('pt-BR')}`

  return (
    <div className="relatorio">
      <h2>
        Relatório {relatorio.tipoRelatorio === 'DIARIO' ? 'diário' : 'mensal'} <small>{periodo}</small>
      </h2>

      <div className="indicadores">
        <Indicador rotulo="Senhas emitidas" valor={resumo.totalEmitidas} />
        <Indicador rotulo="Senhas atendidas" valor={resumo.totalAtendidas} />
        <Indicador rotulo="Não compareceram" valor={resumo.totalNaoCompareceram} />
        <Indicador rotulo="Descartadas" valor={resumo.totalDescartadas} />
        <Indicador rotulo="Tempo médio de atendimento" valor={minutos(resumo.tempoMedioAtendimentoMinutos)} />
        <Indicador rotulo="Tempo médio de espera" valor={minutos(resumo.tempoMedioEsperaMinutos)} />
      </div>

      <div className="relatorio-colunas">
        <div className="cartao">
          <h3>Por prioridade</h3>
          <table className="tabela">
            <thead>
              <tr><th scope="col">Tipo</th><th scope="col">Emitidas</th><th scope="col">Atendidas</th><th scope="col">Tempo médio</th></tr>
            </thead>
            <tbody>
              {Object.keys(TIPOS).map((t) => (
                <tr key={t}>
                  <td><BadgeTipo tipo={t} completo /></td>
                  <td>{resumo.emitidasPorTipo[t]}</td>
                  <td>{resumo.atendidasPorTipo[t]}</td>
                  <td>{minutos(resumo.tempoMedioAtendimentoPorTipoMinutos[t])}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        <div className="cartao">
          <h3>Desempenho por atendente</h3>
          {relatorio.desempenhoPorAtendente.length === 0 ? (
            <p className="dica">Nenhum atendimento concluído no período.</p>
          ) : (
            <table className="tabela">
              <thead>
                <tr><th scope="col">Atendente</th><th scope="col">Atendimentos</th><th scope="col">Tempo médio</th></tr>
              </thead>
              <tbody>
                {relatorio.desempenhoPorAtendente.map((d) => (
                  <tr key={d.atendente}>
                    <td>{d.atendente}</td>
                    <td>{d.atendimentos}</td>
                    <td>{minutos(d.tempoMedioAtendimentoMinutos)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>

      <TabelaPaginada
        titulo="Relatório detalhado das senhas"
        linhas={relatorio.detalhado}
        cabecalho={['Senha', 'Tipo', 'Situação', 'Emissão', 'Atendimento', 'Guichê']}
        chave={(l) => l.numero}
        celulas={(l) => [
          l.numero,
          <BadgeTipo key="t" tipo={l.tipo} />,
          STATUS[l.status],
          dataHora(l.dataHoraEmissao),
          dataHora(l.dataHoraAtendimento),
          l.guiche ?? '',
        ]}
      />

      <TabelaPaginada
        titulo="Relatório de auditoria"
        linhas={relatorio.auditoria}
        cabecalho={['Atendente', 'Guichê', 'Senha', '1ª chamada', '2ª chamada', 'Início', 'Fim', 'Situação']}
        chave={(l) => l.senha}
        celulas={(l) => [
          l.atendente ?? '',
          l.guiche ?? '',
          l.senha,
          dataHora(l.primeiraChamada),
          dataHora(l.segundaChamada),
          dataHora(l.inicioAtendimento),
          dataHora(l.fimAtendimento),
          STATUS[l.status],
        ]}
      />
    </div>
  )
}

function Indicador({ rotulo, valor }) {
  return (
    <div className="indicador cartao">
      <span className="indicador-valor">{valor}</span>
      <span className="indicador-rotulo">{rotulo}</span>
    </div>
  )
}

function TabelaPaginada({ titulo, linhas, cabecalho, chave, celulas }) {
  const [limite, setLimite] = useState(POR_PAGINA)
  const visiveis = linhas.slice(0, limite)

  return (
    <div className="cartao">
      <h3>{titulo} <small>({linhas.length})</small></h3>
      {linhas.length === 0 ? (
        <p className="dica">Sem registros no período.</p>
      ) : (
        <div className="tabela-rolagem">
          <table className="tabela">
            <thead>
              <tr>{cabecalho.map((c) => <th key={c} scope="col">{c}</th>)}</tr>
            </thead>
            <tbody>
              {visiveis.map((l) => (
                <tr key={chave(l)}>
                  {celulas(l).map((valor, i) => <td key={i}>{valor}</td>)}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      {linhas.length > limite && (
        <button type="button" className="botao botao-fantasma" onClick={() => setLimite(limite + POR_PAGINA)}>
          Mostrar mais ({linhas.length - limite} restantes)
        </button>
      )}
    </div>
  )
}
