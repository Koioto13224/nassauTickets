import { TIPOS } from '../utils/formatar'

const DESCRICOES = {
  SP: 'Idosos, gestantes, pessoas com deficiência ou criança de colo',
  SE: 'Retirar o resultado de exames',
  SG: 'Coleta e demais atendimentos',
}

/** Botões para o cliente escolher o tipo de senha (usado no totem e na tela principal). */
export default function EscolhaTipoSenha({ aoEscolher, desabilitado = false, compacto = false }) {
  return (
    <div className={`totem-opcoes ${compacto ? 'totem-opcoes-compacto' : ''}`}>
      {['SP', 'SE', 'SG'].map((tipo) => (
        <button
          key={tipo}
          type="button"
          className={`totem-botao ${TIPOS[tipo].classe}`}
          onClick={() => aoEscolher(tipo)}
          disabled={desabilitado}
        >
          <span className="totem-sigla">{tipo}</span>
          <span className="totem-nome">{TIPOS[tipo].nome}</span>
          <span className="totem-descricao">{DESCRICOES[tipo]}</span>
        </button>
      ))}
    </div>
  )
}
