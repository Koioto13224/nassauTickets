import { dataHora, TIPOS } from '../utils/formatar'

/** Comprovante da senha emitida. */
export default function Comprovante({ senha, aoConcluir }) {
  return (
    <section className="comprovante" aria-live="assertive">
      <p className="comprovante-titulo">Sua senha</p>
      <p className={`comprovante-numero ${TIPOS[senha.tipo].classe}`}>{senha.numeroCurto}</p>
      <p className="comprovante-tipo">{senha.tipoDescricao}</p>
      <dl className="comprovante-dados">
        <div><dt>Código</dt><dd>{senha.codigo}</dd></div>
        <div><dt>Emitida em</dt><dd>{dataHora(senha.emitidaEm)}</dd></div>
        <div>
          <dt>À sua frente</dt>
          <dd>{senha.aFrenteDoMesmoTipo} {senha.aFrenteDoMesmoTipo === 1 ? 'senha' : 'senhas'} do mesmo tipo</dd>
        </div>
      </dl>
      <p className="comprovante-instrucao">Aguarde a chamada no painel.</p>
      <button type="button" className="botao botao-primario botao-grande" onClick={aoConcluir}>
        Concluir
      </button>
    </section>
  )
}
