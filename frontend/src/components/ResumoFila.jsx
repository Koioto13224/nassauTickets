import { TIPOS } from '../utils/formatar'

/** Quantidade de senhas aguardando, por tipo. */
export default function ResumoFila({ fila }) {
  if (!fila) return null
  return (
    <div className="resumo-fila" aria-label="Senhas aguardando na fila">
      {Object.keys(TIPOS).map((tipo) => (
        <div key={tipo} className={`resumo-item ${TIPOS[tipo].classe}`}>
          <span className="resumo-numero">{fila.aguardandoPorTipo?.[tipo] ?? 0}</span>
          <span className="resumo-rotulo">{TIPOS[tipo].nome}</span>
        </div>
      ))}
    </div>
  )
}
