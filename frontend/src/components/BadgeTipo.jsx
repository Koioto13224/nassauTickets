import { TIPOS } from '../utils/formatar'

/** Etiqueta colorida com o tipo da senha (SP, SE, SG). */
export default function BadgeTipo({ tipo, completo = false }) {
  const info = TIPOS[tipo]
  if (!info) return null
  return (
    <span className={`badge ${info.classe}`} title={info.nome}>
      {tipo}{completo && ` · ${info.nome}`}
    </span>
  )
}
